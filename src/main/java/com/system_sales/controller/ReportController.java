package com.system_sales.controller;

import com.system_sales.dto.ApiResponse;
import com.system_sales.dto.SalesReportResponse;
import com.system_sales.dto.StockLogReportResponse;
import com.system_sales.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping(path = "/sales", produces = "application/json")
    public ResponseEntity<ApiResponse<SalesReportResponse>> getSalesReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start_date,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end_date) {
        SalesReportResponse data = reportService.getSalesReport(start_date, end_date);
        return ResponseEntity.ok(
                ApiResponse.<SalesReportResponse>builder()
                        .message("Sales report fetched successfully")
                        .data(data)
                        .errors(null)
                        .build()
        );
    }

    @GetMapping(path = "/stock-log", produces = "application/json")
    public ResponseEntity<ApiResponse<StockLogReportResponse>> getStockLogReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start_date,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end_date) {
        StockLogReportResponse data = reportService.getStockLogReport(start_date, end_date);
        return ResponseEntity.ok(
                ApiResponse.<StockLogReportResponse>builder()
                        .message("Stock log report fetched successfully")
                        .data(data)
                        .errors(null)
                        .build()
        );
    }
}
