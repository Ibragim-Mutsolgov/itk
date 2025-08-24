package com.testproject.itk.dto;

import com.testproject.itk.util.OperationType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RequestChangeBalanceDto {

    private UUID walletId;

    private OperationType operationType;

    private BigDecimal amount;
}
