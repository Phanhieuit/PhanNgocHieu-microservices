package com.example.orderservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.hamcrest.Matchers.lessThan;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AsyncDemoTests {
    @Autowired MockMvc mvc;

    @Test void asyncEmailReturnsWithoutWaitingFiveSeconds() throws Exception {
        mvc.perform(post("/api/demo/order/async"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Đặt hàng thành công; email đang xử lý nền"))
                .andExpect(jsonPath("$.responseTimeMs", lessThan(4500)));
    }
}
