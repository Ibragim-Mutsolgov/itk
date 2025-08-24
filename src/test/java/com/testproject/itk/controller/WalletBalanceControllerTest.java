package com.testproject.itk.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.testproject.itk.dto.ResponseWalletBalanceDto;
import com.testproject.itk.util.RequestService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.math.BigDecimal;
import java.util.UUID;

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
class WalletBalanceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RequestService service;

    private String url;

    private UUID uuid;

    @BeforeEach
    void setUp() {
        url = "http://localhost:8080/api/v1/wallets/";

        uuid = UUID.fromString("e129a15b-d60c-44db-b771-f9552b700611");
    }

    // Для случая, когда счет с UUID есть в базе данных
    @Test
    void balance() throws Exception {
        MvcResult response = service.request(MockMvcRequestBuilders
                .get(url + uuid), mockMvc);

        ResponseWalletBalanceDto result = objectMapper.readValue(response.getResponse().getContentAsString(),
                ResponseWalletBalanceDto.class);
        Assertions.assertEquals(new BigDecimal("1000.00"), result.getAmount());
    }

    // Для случая, когда счета с UUID нет в базе данных
    @Test
    void notFoundUUID() throws Exception {
        uuid = UUID.fromString("e129a15b-d60c-44db-b771-f9552b700");
        String waitResponse = "Счет с UUID = " + uuid + " не найден!";

        MvcResult response = service.request(MockMvcRequestBuilders
                .get(url + uuid), mockMvc);

        Assertions.assertEquals(waitResponse, response.getResponse().getContentAsString());
    }
}