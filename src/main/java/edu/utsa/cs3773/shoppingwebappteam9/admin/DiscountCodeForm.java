package edu.utsa.cs3773.shoppingwebappteam9.admin;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/** The admin's "new discount code" form. Limits match domain.DiscountCode. */
public class DiscountCodeForm {

    @NotBlank(message = "Code is required")
    @Pattern(regexp = "^\\s*[A-Za-z0-9_-]{3,30}\\s*$",
            message = "Use 3–30 letters, numbers, dashes or underscores")
    private String code;

    @NotNull(message = "Percent off is required")
    @Min(value = 1, message = "Percent off must be between 1 and 100")
    @Max(value = 100, message = "Percent off must be between 1 and 100")
    private Integer percentOff;

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public Integer getPercentOff() { return percentOff; }
    public void setPercentOff(Integer percentOff) { this.percentOff = percentOff; }
}
