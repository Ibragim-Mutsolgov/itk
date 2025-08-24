package com.testproject.itk.util;

import org.springframework.stereotype.Component;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@Component
public class RequestService {

    public MvcResult request(MockHttpServletRequestBuilder builder, MockMvc mockMvc)
            throws Exception {
        return mockMvc.perform(builder).andReturn();
    }
}
