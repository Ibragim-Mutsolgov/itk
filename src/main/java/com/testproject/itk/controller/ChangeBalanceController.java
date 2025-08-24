package com.testproject.itk.controller;

import com.testproject.itk.dto.RequestChangeBalanceDto;
import com.testproject.itk.dto.ResponseChangeBalanceDto;
import com.testproject.itk.service.ChangeBalanceService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping(method = RequestMethod.POST, path = "/api/v1/wallet")
public class ChangeBalanceController {

    private final ChangeBalanceService service;

    private final Logger logger = LoggerFactory.getLogger(ChangeBalanceController.class);

    @PostMapping
    public ResponseEntity<?> change(@RequestBody RequestChangeBalanceDto request) {
        logger.info("Запрашивается изменение счета для UUID = {}", request.getWalletId());
        ResponseEntity<?> responseEntity;
        ResponseChangeBalanceDto response = service.changeBalance(request.getWalletId(),
                request.getOperationType(), request.getAmount());

        if (response.getAmount() == null) {
            responseEntity =  new ResponseEntity<>(response.getMessage(),
                    HttpStatus.BAD_REQUEST);
        } else {
            responseEntity = new ResponseEntity<>(response, HttpStatus.OK);
        }
        return responseEntity;
    }
}
