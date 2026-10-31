package edu.utsa.cs3773.shoppingwebappteam9.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * A percent-off code (decision D3: percent only). Created in Figgy's admin
 * (A3), looked up and applied in Amir's cart (C3).
 *
 * <p>Codes are stored upper-case, so {@code team9} and {@code TEAM9} are the
 * same code. Look them up with {@code DiscountCodeRepository.findByCodeIgnoreCase}.
 */
@Entity
@Table(name = "discount_codes")
public class DiscountCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 30)
    @Column(length = 30, nullable = false, unique = true)
    private String code;

    @Min(1)
    @Max(100)
    @Column(nullable = false)
    private int percentOff;

    protected DiscountCode() {
    }

    public DiscountCode(String code, int percentOff) {
        setCode(code);
        this.percentOff = percentOff;
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public int getPercentOff() { return percentOff; }
    public void setPercentOff(int percentOff) { this.percentOff = percentOff; }

    public void setCode(String code) {
        this.code = code == null ? null : code.trim().toUpperCase(Locale.ROOT);
    }

    /** The dollar amount this code takes off {@code subtotal}, rounded to the cent. */
    public BigDecimal discountOn(BigDecimal subtotal) {
        return subtotal.multiply(BigDecimal.valueOf(percentOff))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }
}
