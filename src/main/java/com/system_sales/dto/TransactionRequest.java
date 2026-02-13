package com.system_sales.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.*;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TransactionRequest {

    @Valid
    @NotEmpty(message = "At least one detail item is required")
    private List<TransactionDetailItem> details;
}
