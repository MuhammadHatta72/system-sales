package com.system_sales.dto;

import lombok.*;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SupplierResponse {

    private Long id;
    private String supplierName;
    private String contact;
    private String address;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
