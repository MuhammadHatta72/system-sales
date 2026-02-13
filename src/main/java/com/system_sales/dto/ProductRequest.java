package com.system_sales.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;

/**
 * Request untuk create/update produk. Pada update, hanya field yang dikirim (tidak null) yang diubah.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProductRequest {

    @Size(max = 50)
    private String sku;

    @Size(max = 100)
    private String productName;

    private Long categoryId;
    private Long supplierId;

    @Min(0)
    private Integer currentStock;

    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal price;
}
