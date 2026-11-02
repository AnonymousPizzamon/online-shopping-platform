package edu.utsa.cs3773.shoppingwebappteam9.admin;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * One-time upgrade: listings used to have a fixed list of colors (table
 * item_colors). They now have custom fields, so each item's colors become a
 * "Color" field and the old table is dropped. Does nothing once that's done,
 * or on a database that never had colors.
 */
@Component
public class LegacyColorMigration implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(LegacyColorMigration.class);

    private final JdbcTemplate jdbc;

    public LegacyColorMigration(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Boolean exists = jdbc.queryForObject("select to_regclass('item_colors') is not null", Boolean.class);
        if (!Boolean.TRUE.equals(exists)) {
            return;
        }
        // Items that already have fields keep them; only color-only items are converted.
        int moved = jdbc.update("""
                insert into item_fields (item_id, sort_order, field_name, field_values)
                select c.item_id, 0, 'Color', string_agg(c.color, ', ' order by c.sort_order)
                from item_colors c
                where not exists (select 1 from item_fields f where f.item_id = c.item_id)
                group by c.item_id
                """);
        jdbc.execute("drop table item_colors");
        log.info("Moved colors on {} listing(s) into a \"Color\" custom field", moved);
    }
}
