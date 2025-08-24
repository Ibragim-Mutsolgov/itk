package com.testproject.itk.controller;

import com.testproject.itk.dto.ResponseChangeBalanceDto;
import com.testproject.itk.model.Wallet;
import com.testproject.itk.repository.WalletRepository;
import com.testproject.itk.service.ChangeBalanceService;
import com.testproject.itk.util.OperationType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@AutoConfigureMockMvc
public class HighConcurrencyTest {

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private ChangeBalanceService changeBalanceService;

    private UUID walletUUID;

    @BeforeEach
    public void setup() {
        Wallet wallet = new Wallet();
        wallet.setAmount(BigDecimal.valueOf(1_000));
        wallet.setVersion(1L);
        wallet = walletRepository.save(wallet);
        walletUUID = wallet.getWalletUUID();
    }

    @Test
    void highConcurrency() throws InterruptedException {
        int countThreads = 50;
        int operationThreads = 20;
        int totalOperations = countThreads * operationThreads;

        ExecutorService executor = Executors.newFixedThreadPool(countThreads);
        CountDownLatch latch = new CountDownLatch(totalOperations);

        AtomicInteger failedOperations = new AtomicInteger(0);
        List<ResponseChangeBalanceDto> successfulResponses = Collections.synchronizedList(new ArrayList<>());

        for (int i = 0; i < totalOperations; i++) {
            executor.submit(() -> {
                int retries = 3;
                boolean success = false;

                while (!success && retries > 0) {
                    try {
                        ResponseChangeBalanceDto response = changeBalanceService
                                .changeBalance(walletUUID, OperationType.WITHDRAW,
                                        BigDecimal.ONE);
                        if (response.isSuccess()) {
                            successfulResponses.add(response);
                            success = true;
                        } else {
                            retries--;
                            Thread.sleep(50);
                        }
                    } catch (Exception e) {
                        retries--;
                    }
                }

                if (!success) {
                    failedOperations.incrementAndGet();
                    System.err.println("Операция не удалась после нескольких попыток");
                }
                latch.countDown();
            });
        }

        latch.await();
        executor.shutdown();

        BigDecimal totalWithdrawn = BigDecimal.valueOf(successfulResponses.size());

        Wallet wallet = walletRepository.findById(walletUUID).orElseThrow();
        BigDecimal expectedBalance = BigDecimal.valueOf(1000).subtract(totalWithdrawn);

        System.out.println("Итоговый баланс: " + wallet.getAmount());
        System.out.println("Успешных операций: " + successfulResponses.size());
        System.out.println("Неуспешных операций: " + failedOperations.get());
        System.out.println("Ожидаемый баланс: " + expectedBalance);

        assertEquals(0, expectedBalance.compareTo(wallet.getAmount()),
                "Итоговый баланс не совпадает с ожидаемым после всех операций");
    }
}
