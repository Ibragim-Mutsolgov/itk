package com.testproject.itk.configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.testproject.itk.dto.RequestChangeBalanceDto;
import com.testproject.itk.util.CachedBodyHttpServletRequest;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.*;
import java.util.UUID;

@Component
public class RequestFilterConfiguration extends OncePerRequestFilter {

    private final Logger logger = LoggerFactory.getLogger(RequestFilterConfiguration.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain)
            throws ServletException, IOException {
        try {
            if (request.getRequestURL().toString().startsWith("http://localhost:8080/api/v1/wallets")) {
                UUID.fromString(request.getRequestURL().substring(37));
                doFilter(request, response, filterChain);
            } else if (request.getRequestURL().toString().startsWith("http://localhost:8080/api/v1/wallet")) {
                String body = request.getReader().lines()
                        .reduce("", (accumulator, actual) -> accumulator + actual);
                RequestChangeBalanceDto dto = new ObjectMapper().readValue(body, RequestChangeBalanceDto.class);
                System.out.println(dto.getAmount());
                HttpServletRequest wrappedRequest = new CachedBodyHttpServletRequest(request, body);
                doFilter(wrappedRequest, response, filterChain);
            }
        } catch (IllegalArgumentException | StringIndexOutOfBoundsException e) {
            returnMessage(response, "Неверно указан UUID!");
        } catch (InvalidFormatException e) {
            returnMessage(response, "Неверно указано тело запроса!");
        }
    }

    private void returnMessage(HttpServletResponse response, String message) throws IOException {
        logger.info(message);
        response.setStatus(HttpStatus.BAD_REQUEST.value());
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        out.println(message);
        out.close();
    }
}
