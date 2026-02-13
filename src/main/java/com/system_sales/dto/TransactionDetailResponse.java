package com.system_sales.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TransactionDetailResponse {

    private Long productId;
    private String productName;
    private Integer qty;
    private BigDecimal price;
    private BigDecimal totalPrice;
}
