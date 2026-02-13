package com.system_sales.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Payload dari Kafka (dikirim Frontend/system-sales). Digunakan consumer untuk persist.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SalesTransactionPayload {

    private LocalDate transactionDate;
    private BigDecimal totalPrice;
    private List<SalesTransactionDetailPayload> details;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class SalesTransactionDetailPayload {
        private Long productId;
        private String productName;
        private Integer qty;
        private BigDecimal price;
        private BigDecimal totalPrice;
    }
}
