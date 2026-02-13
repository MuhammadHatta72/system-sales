package com.system_sales.service;

import com.system_sales.dto.*;
import com.system_sales.model.TransactionDetail;
import com.system_sales.model.TransactionHistory;
import com.system_sales.model.StockLog;
import com.system_sales.repository.TransactionHistoryRepository;
import com.system_sales.repository.StockLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final TransactionHistoryRepository transactionHistoryRepository;
    private final StockLogRepository stockLogRepository;

    public SalesReportResponse getSalesReport(LocalDate startDate, LocalDate endDate) {
        if (startDate == null) startDate = LocalDate.now().minusYears(1);
        if (endDate == null) endDate = LocalDate.now();

        List<TransactionHistory> transactions = transactionHistoryRepository.findByTransactionDateBetween(startDate, endDate);
        List<TransactionResponse> responses = transactions.stream().map(this::toTransactionResponse).toList();
        BigDecimal totalSales = responses.stream()
                .map(TransactionResponse::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return SalesReportResponse.builder()
                .startDate(startDate)
                .endDate(endDate)
                .transactions(responses)
                .totalSales(totalSales)
                .build();
    }

    public StockLogReportResponse getStockLogReport(LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate != null ? startDate.atStartOfDay() : LocalDateTime.now().minusYears(1);
        LocalDateTime end = endDate != null ? endDate.atTime(LocalTime.MAX) : LocalDateTime.now();

        List<StockLog> items = stockLogRepository.findByCreatedAtBetween(start, end);
        List<StockLogItemResponse> responses = items.stream().map(this::toStockLogItemResponse).toList();

        return StockLogReportResponse.builder()
                .startDate(start)
                .endDate(end)
                .items(responses)
                .build();
    }

    private TransactionResponse toTransactionResponse(TransactionHistory entity) {
        List<TransactionDetailResponse> detailResponses = entity.getDetails().stream()
                .map(this::toDetailResponse)
                .toList();
        return TransactionResponse.builder()
                .id(entity.getId())
                .transactionDate(entity.getTransactionDate())
                .totalPrice(entity.getTotalPrice())
                .createdAt(entity.getCreatedAt())
                .details(detailResponses)
                .build();
    }

    private TransactionDetailResponse toDetailResponse(TransactionDetail d) {
        Long productId = d.getProduct() != null ? d.getProduct().getId() : d.getProductIdRef();
        String productName = d.getProduct() != null ? d.getProduct().getProductName() : d.getProductNameKafka();
        return TransactionDetailResponse.builder()
                .productId(productId)
                .productName(productName)
                .qty(d.getQty())
                .price(d.getPrice())
                .totalPrice(d.getTotalPrice())
                .build();
    }

    private StockLogItemResponse toStockLogItemResponse(StockLog s) {
        Long productId = s.getProduct() != null ? s.getProduct().getId() : null;
        String productName = s.getProduct() != null ? s.getProduct().getProductName() : null;
        return StockLogItemResponse.builder()
                .id(s.getId())
                .productId(productId)
                .productName(productName)
                .quantityChange(s.getQuantityChange())
                .logType(s.getLogType())
                .createdAt(s.getCreatedAt())
                .build();
    }
}
