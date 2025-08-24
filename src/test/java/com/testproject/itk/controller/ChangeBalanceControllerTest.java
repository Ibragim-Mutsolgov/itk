package com.testproject.itk.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.testproject.itk.dto.RequestChangeBalanceDto;
import com.testproject.itk.dto.ResponseChangeBalanceDto;
import com.testproject.itk.repository.WalletRepository;
import com.testproject.itk.util.OperationType;
import com.testproject.itk.util.RequestService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.math.BigDecimal;
import java.util.UUID;

@EnableRetry
@SpringBootTest
@AutoConfigureMockMvc
@Sql(
        executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS,
        scripts = "/db/initialization/data.sql"
)
@Sql(
        executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS,
        scripts = "/db/initialization/clean.sql"
)
class ChangeBalanceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private WalletRepository repository;

    @Autowired
    private RequestService service;

    private RequestChangeBalanceDto dto;

    private String body;

    private BigDecimal amount;

    private String url;

    @BeforeEach
    void setUp() {
        url = "http://localhost:8080/api/v1/wallet";

        UUID uuid = UUID.fromString("e129a15b-d60c-44db-b771-f9552b700611");

        dto = new RequestChangeBalanceDto();
        dto.setWalletId(uuid);
        dto.setAmount(new BigDecimal("1000.00"));

        amount = repository.findById(dto.getWalletId())
                .orElseThrow()
                .getAmount();
    }

    // Для случая, когда увеличиваем сумму
    @Test
    void changeDeposit() throws Exception {
        dto.setOperationType(OperationType.DEPOSIT);
        body = objectMapper.writeValueAsString(dto);

        MvcResult response = service.request(MockMvcRequestBuilders
                .post(url)
                .content(body)
                .contentType(MediaType.APPLICATION_JSON), mockMvc);

        ResponseChangeBalanceDto result = objectMapper.readValue(
                response.getResponse().getContentAsString(), ResponseChangeBalanceDto.class);

        Assertions.assertEquals(0,
                amount.add(dto.getAmount()).compareTo(result.getAmount()));
    }

    // Для случая, когда уменьшаем сумму
    @Test
    void changeWithdraw() throws Exception {
        dto.setOperationType(OperationType.WITHDRAW);
        body = objectMapper.writeValueAsString(dto);

        MvcResult response = service.request(MockMvcRequestBuilders
                .post(url)
                .content(body)
                .contentType(MediaType.APPLICATION_JSON), mockMvc);

        BigDecimal expectedBalance = amount.subtract(dto.getAmount());
        ResponseChangeBalanceDto result = objectMapper.readValue
                (response.getResponse().getContentAsString(), ResponseChangeBalanceDto.class);

        Assertions.assertEquals(0, expectedBalance.compareTo(result.getAmount()));
    }

    // Для случая, когда недостаточно денег
    @Test
    void haventMoney() throws Exception {
        dto.setOperationType(OperationType.WITHDRAW);
        dto.setAmount(amount.add(new BigDecimal("1.00")));
        body = objectMapper.writeValueAsString(dto);

        MvcResult response = service.request(MockMvcRequestBuilders
                .post(url)
                .content(body)
                .contentType(MediaType.APPLICATION_JSON), mockMvc);

        String result = response.getResponse().getContentAsString();

        Assertions.assertEquals("Недостаточно средств: не хватает " +
                (dto.getAmount().subtract(amount)), result);
    }

    // Для случая, когда счета с UUID нет в базе данных
    @Test
    void notFoundUUID() throws Exception {
        dto.setWalletId(UUID.fromString("e129a15b-d60c-44db-b771-f9552b700"));
        dto.setOperationType(OperationType.DEPOSIT);
        body = objectMapper.writeValueAsString(dto);

        MvcResult response = service.request(MockMvcRequestBuilders
                .post(url)
                .content(body)
                .contentType(MediaType.APPLICATION_JSON), mockMvc);

        String result = response.getResponse().getContentAsString();

        Assertions.assertEquals("Счёт с UUID = " + dto.getWalletId() + " не найден!",
                result);
    }
}