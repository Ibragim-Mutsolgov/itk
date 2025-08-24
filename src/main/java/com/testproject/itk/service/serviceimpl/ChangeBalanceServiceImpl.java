package com.testproject.itk.service.serviceimpl;

import com.testproject.itk.dto.ResponseChangeBalanceDto;
import com.testproject.itk.model.Wallet;
import com.testproject.itk.repository.WalletRepository;
import com.testproject.itk.service.ChangeBalanceService;
import com.testproject.itk.util.OperationType;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChangeBalanceServiceImpl implements ChangeBalanceService {

    private final WalletRepository repository;

    private final Logger logger = LoggerFactory.getLogger(ChangeBalanceServiceImpl.class);

    @Override
    @Transactional
    @Retryable(
            retryFor = {
                    ObjectOptimisticLockingFailureException.class,
                    OptimisticLockingFailureException.class
            },
            backoff = @Backoff(delay = 50)
    )
    public ResponseChangeBalanceDto changeBalance(UUID walletUUID,
                                                  OperationType operationType,
                                                  BigDecimal amount) {
        logger.info("Изменение баланса кошелька {} на сумму {}", walletUUID, amount);
        ResponseChangeBalanceDto response = new ResponseChangeBalanceDto();

        if (amount != null && amount.compareTo(BigDecimal.ZERO) > 0) {
            Wallet wallet = repository.findByIdForUpdate(walletUUID);

            if (wallet == null) {
                String msg = "Счёт с UUID = " + walletUUID + " не найден!";
                logger.info(msg);
                response.setSuccess(false);
                response.setMessage(msg);
            } else {
                BigDecimal currentBalance = wallet.getAmount();
                String message;

                if (operationType == OperationType.WITHDRAW) {
                    if (currentBalance.compareTo(amount) < 0) {
                        message = "Недостаточно средств: не хватает " + amount.subtract(currentBalance);
                        logger.info(message);
                        response.setSuccess(false);
                        response.setMessage(message);
                        return response;
                    }
                    wallet.setAmount(currentBalance.subtract(amount));
                    message = "Произведено списание средств. Новый баланс: " + wallet.getAmount();
                } else {
                    wallet.setAmount(currentBalance.add(amount));
                    message = "Произведено пополнение. Новый баланс: " + wallet.getAmount();
                }
                repository.save(wallet);
                logger.info(message);
                response.setWalletUUID(wallet.getWalletUUID());
                response.setAmount(wallet.getAmount());
                response.setMessage(message);
                response.setSuccess(true);
            }
        } else {
            response.setSuccess(false);
            response.setMessage("Сумма должна быть положительной");
            logger.info(response.getMessage());
        }
        return response;
    }
}
