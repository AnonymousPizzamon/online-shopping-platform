package edu.utsa.cs3773.shoppingwebappteam9.admin;

import edu.utsa.cs3773.shoppingwebappteam9.TestcontainersConfiguration;
import edu.utsa.cs3773.shoppingwebappteam9.catalog.Item;
import edu.utsa.cs3773.shoppingwebappteam9.catalog.ItemField;
import edu.utsa.cs3773.shoppingwebappteam9.catalog.ItemRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class LegacyColorMigrationTests {

    @Autowired
    private LegacyColorMigration migration;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @Test
    void oldColorsBecomeAColorFieldAndTheTableIsDropped() {
        Item withColors = itemRepository.save(new Item("Old Mug", "Has colors.", new BigDecimal("5.00"), null, 1, "x.svg"));
        Item withFields = new Item("New Mug", "Has fields.", new BigDecimal("5.00"), null, 1, "x.svg");
        withFields.setFields(List.of(new ItemField("Size", List.of("Large"))));
        withFields = itemRepository.save(withFields);

        // Recreate the old table the way the previous version of Item mapped it.
        jdbc.execute("create table item_colors (item_id bigint not null, sort_order integer not null, "
                + "color varchar(40) not null, primary key (item_id, sort_order))");
        jdbc.update("insert into item_colors values (?, 0, 'Red'), (?, 1, 'Blue'), (?, 0, 'Green')",
                withColors.getId(), withColors.getId(), withFields.getId());

        transactionTemplate.executeWithoutResult(status -> migration.run());

        Item converted = itemRepository.findById(withColors.getId()).orElseThrow();
        assertThat(converted.getFields()).hasSize(1);
        assertThat(converted.getFields().get(0).getName()).isEqualTo("Color");
        assertThat(converted.getFields().get(0).getValues()).containsExactly("Red", "Blue");
        // An item that already had fields is left alone.
        assertThat(itemRepository.findById(withFields.getId()).orElseThrow().getFields())
                .extracting(ItemField::getName).containsExactly("Size");
        assertThat(jdbc.queryForObject("select to_regclass('item_colors') is null", Boolean.class)).isTrue();

        // Running again is harmless.
        transactionTemplate.executeWithoutResult(status -> migration.run());
    }
}
