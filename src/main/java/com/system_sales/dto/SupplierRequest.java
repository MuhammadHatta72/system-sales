package com.system_sales.dto;

import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SupplierRequest {

    @Size(max = 100)
    private String supplierName;

    @Size(max = 20)
    private String contact;

    private String address;
}
