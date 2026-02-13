package com.system_sales.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TransactionResponse {

    private Long id;
    private LocalDate transactionDate;
    private BigDecimal totalPrice;
    private LocalDateTime createdAt;
    private List<TransactionDetailResponse> details;
}
