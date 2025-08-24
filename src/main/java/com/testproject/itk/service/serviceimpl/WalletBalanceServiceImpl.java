package com.testproject.itk.service.serviceimpl;

import com.testproject.itk.dto.ResponseWalletBalanceDto;
import com.testproject.itk.model.Wallet;
import com.testproject.itk.repository.WalletRepository;
import com.testproject.itk.service.WalletBalanceService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WalletBalanceServiceImpl implements WalletBalanceService {

    private final WalletRepository repository;

    private final Logger logger = LoggerFactory.getLogger(WalletBalanceServiceImpl.class);

    @Override
    @Transactional
    public ResponseWalletBalanceDto amount(String walletUUID) {
        String message;
        logger.info("Осуществялется поиск счета с UUID = {}", walletUUID);
        Optional<Wallet> wallet = repository.findById(UUID.fromString(walletUUID));
        ResponseWalletBalanceDto responseWalletBalanceDto = new  ResponseWalletBalanceDto();

        if (wallet.isPresent()) {
            logger.info("Счет с UUID = {} найден! Баланс счета составляет {}",
                    walletUUID, wallet.get().getAmount());
            responseWalletBalanceDto.setAmount(wallet.get().getAmount());
        } else {
            message = "Счет с UUID = " + walletUUID + " не найден!";
            logger.info(message);
            responseWalletBalanceDto.setMessage(message);
        }
        return responseWalletBalanceDto;
    }
}
