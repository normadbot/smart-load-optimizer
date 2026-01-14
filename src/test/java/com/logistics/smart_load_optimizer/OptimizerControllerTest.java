package com.logistics.smart_load_optimizer;

import com.logistics.smart_load_optimizer.controller.OptimizerController;
import com.logistics.smart_load_optimizer.service.OptimizerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OptimizerController.class)
public class OptimizerControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OptimizerService optimizerService;

    @Test
    void shouldReturnBadRequestWhenTruckIsMissing() throws Exception {

        String invalidJson = """
            {
              "orders": []
            }
        """;

        mockMvc.perform(post("/api/v1/load-optimizer/optimize")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }
}
