package com.testproject.itk.controller;

import com.testproject.itk.dto.ResponseWalletBalanceDto;
import com.testproject.itk.service.WalletBalanceService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping(method = RequestMethod.GET, path = "/api/v1/wallets/{WALLET_UUID}")
public class WalletBalanceController {

    private final WalletBalanceService service;

    private final Logger logger =  LoggerFactory.getLogger(WalletBalanceController.class);

    @GetMapping
    public ResponseEntity<?> balance(@PathVariable String WALLET_UUID) {
        logger.info("Запрашивается информация по балансу для счета с UUID = {}", WALLET_UUID);
        ResponseEntity<?> responseEntity;
        ResponseWalletBalanceDto response = service.amount(WALLET_UUID);

        if (response.getMessage() == null) {
            responseEntity = new ResponseEntity<>(response,
                    HttpStatus.OK);
        } else {
            responseEntity = new ResponseEntity<>(
                    response.getMessage(),
                    HttpStatus.NOT_FOUND);
        }
        return responseEntity;
    }
}
