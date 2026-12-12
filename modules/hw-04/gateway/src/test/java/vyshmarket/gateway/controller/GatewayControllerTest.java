package vyshmarket.gateway.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import vyshmarket.gateway.client.ServiceClient;

class GatewayControllerTest {

    private final ServiceClient orders = mock(ServiceClient.class);
    private final ServiceClient payments = mock(ServiceClient.class);

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders
                .standaloneSetup(new GatewayController(orders, payments))
                .build();
    }

    @Test
    void forwardsOrderCreation() throws Exception {
        when(orders.forward(eq(HttpMethod.POST), eq("/orders"), eq("student"),
                eq("application/json"), any(byte[].class)))
                .thenReturn(ResponseEntity.status(201).body(new byte[0]));

        mvc.perform(post("/orders").header("user_id", "student")
                        .contentType("application/json").content("{}"))
                .andExpect(status().isCreated());
    }

    @Test
    void forwardsBalanceAndKeepsError() throws Exception {
        byte[] error = "Account not found".getBytes(
                java.nio.charset.StandardCharsets.UTF_8);
        when(payments.forward(HttpMethod.GET, "/accounts/balance", "student",
                null, null)).thenReturn(ResponseEntity.status(404).body(error));

        mvc.perform(get("/accounts/balance").header("user_id", "student"))
                .andExpect(status().isNotFound())
                .andExpect(content().bytes(error));
    }
}
