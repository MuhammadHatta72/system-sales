package com.system_sales.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class StockLogReportResponse {

    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private List<StockLogItemResponse> items;
}
