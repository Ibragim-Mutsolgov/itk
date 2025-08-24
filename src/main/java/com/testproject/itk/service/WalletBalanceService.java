package com.testproject.itk.service;

import com.testproject.itk.dto.ResponseWalletBalanceDto;

public interface WalletBalanceService {
    ResponseWalletBalanceDto amount(String uuid);
}
