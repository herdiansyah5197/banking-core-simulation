package id.banking.coresimulation;

import id.banking.coresimulation.controller.TransactionController;
import id.banking.coresimulation.exception.InsufficientBalanceException;
import id.banking.coresimulation.service.TransactionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.MediaType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransactionController.class)
class TransactionControllerTest {
    @Autowired MockMvc mvc;
    @MockBean TransactionService service;

    @Test
    void rejectsInvalidJsonAndMissingKeyBeforeCallingService() throws Exception {
        mvc.perform(post("/v1/gateway/transaction/transfer-on-us").contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"amount":-1,"sourceAccountNumber":"A","destinationAccountNumber":"B","destinationName":"Receiver"}
                    """))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errorCode").value("core-002"));
        mvc.perform(post("/v1/gateway/transaction/transfer-on-us").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errorCode").value("core-002"));
        verifyNoInteractions(service);
    }

    @Test
    void returnsBusinessErrorWithoutLeakingInternalFailures() throws Exception {
        when(service.transferOnUs(any())).thenThrow(new InsufficientBalanceException("Insufficient available balance"))
                .thenThrow(new IllegalStateException("jdbc secret details"));
        String body = """
                {"amount":1,"sourceAccountNumber":"A","destinationAccountNumber":"B","destinationName":"Receiver","idempotencyKey":"key"}
                """;
        mvc.perform(post("/v1/gateway/transaction/transfer-on-us").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isUnprocessableEntity()).andExpect(jsonPath("$.errorCode").value("core-003"));
        mvc.perform(post("/v1/gateway/transaction/transfer-on-us").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isInternalServerError()).andExpect(jsonPath("$.message").value("Internal server error"));
    }
}
