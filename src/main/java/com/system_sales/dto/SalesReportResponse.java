package com.system_sales.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SalesReportResponse {

    private LocalDate startDate;
    private LocalDate endDate;
    private List<TransactionResponse> transactions;
    private BigDecimal totalSales;
}
