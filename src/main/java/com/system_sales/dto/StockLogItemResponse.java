package com.system_sales.dto;

import lombok.*;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class StockLogItemResponse {

    private Long id;
    private Long productId;
    private String productName;
    private Integer quantityChange;
    private String logType;
    private LocalDateTime createdAt;
}
