package com.zivora.Response;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class OrderLineRequest {

    @NotBlank
    @Size(max = 50)
    private String productId;

    @NotBlank
    @Pattern(regexp = "XS|S|M|L|XL")
    private String size;

    @Min(1)
    @Max(10)
    private int quantity;
}
