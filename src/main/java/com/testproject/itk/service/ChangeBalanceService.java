package com.testproject.itk.service;

import com.testproject.itk.dto.ResponseChangeBalanceDto;
import com.testproject.itk.util.OperationType;

import java.math.BigDecimal;
import java.util.UUID;

public interface ChangeBalanceService {
    ResponseChangeBalanceDto changeBalance(UUID walletUUID,
                                           OperationType operationType,
                                           BigDecimal amount);
}
