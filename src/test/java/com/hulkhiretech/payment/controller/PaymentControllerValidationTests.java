package com.hulkhiretech.payment.controller;

import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.hulkhiretech.payment.exception.GlobalExceptionHandler;
import com.hulkhiretech.payment.service.interfaces.PaymentService;

class PaymentControllerValidationTests {

    private static final String VALID_PAYMENT = """
            {
              "user": {"endUserId": "user-123"},
              "payment": {
                "totalAmount": 100,
                "currency": "USD",
                "paymentType": "SALE",
                "paymentMethod": "APM",
                "provider": "STRIPE",
                "merchantTxnRef": "order-123",
                "cancelUrl": "http://localhost:8080/cancel",
                "successUrl": "https://example.com/success?session_id={CHECKOUT_SESSION_ID}",
                "lineItems": [
                                    {"quantity": 2, "currency": "usd", "productName": "Notebook", "unitAmount": 40},
                                    {"quantity": 1, "currency": "usd", "productName": "Sample", "unitAmount": 0},
                                    {"quantity": 1, "currency": "usd", "productName": "Pencil", "unitAmount": 20}
                ]
              }
            }
            """;

    private static final String TOTAL_MISMATCH =
            "payment.totalAmount: must equal the sum of quantity × unit amount across all line items";

    private final PaymentService paymentService = mock(PaymentService.class);
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new PaymentController(paymentService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void acceptsValidPaymentWithoutOptionalContactDetails() throws Exception {
        submit(VALID_PAYMENT)
                .andExpect(result -> assertNull(result.getResolvedException()))
                .andExpect(status().isOk());
        verify(paymentService).createPayment(any());
    }

    @ParameterizedTest
    @ValueSource(ints = {99, 101})
    void rejectsTotalsThatDoNotMatchTheLineItems(int declaredTotal) throws Exception {
        submit(VALID_PAYMENT.replace("\"totalAmount\": 100", "\"totalAmount\": " + declaredTotal))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("10016"))
                .andExpect(jsonPath("$.errorMessage").value(containsString(TOTAL_MISMATCH)));
        verifyNoInteractions(paymentService);
    }

    @Test
    void rejectsTotalThatWouldMatchOnlyIfTheProductOverflowedAnInteger() throws Exception {
        String invalid = VALID_PAYMENT.replace("\"totalAmount\": 100", "\"totalAmount\": 131093")
                .replace("\"quantity\": 2", "\"quantity\": 65537")
                .replace("\"unitAmount\": 40", "\"unitAmount\": 65537");

        submit(invalid)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorMessage").value(containsString(TOTAL_MISMATCH)));
        verifyNoInteractions(paymentService);
    }

    @Test
    void reportsInvalidLineAmountInsteadOfATotalMismatch() throws Exception {
        String invalid = VALID_PAYMENT.replace("\"totalAmount\": 100", "\"totalAmount\": 1")
                .replace("\"unitAmount\": 20", "\"unitAmount\": -1");

        submit(invalid)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorMessage").value(allOf(
                        containsString("payment.lineItems[2].unitAmount:"),
                        not(containsString("payment.totalAmount:")))));
        verifyNoInteractions(paymentService);
    }

    @Test
    void rejectsMissingNestedObjects() throws Exception {
        submit("{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("10016"))
                .andExpect(jsonPath("$.errorMessage").value(allOf(containsString("user:"), containsString("payment:"))));
        verifyNoInteractions(paymentService);
    }

    @Test
    void reportsNestedFieldErrorsWithoutEchoingSubmittedValues() throws Exception {
        String invalid = VALID_PAYMENT
                .replace("\"endUserId\": \"user-123\"", "\"endUserId\": \"user-123\", \"email\": \"not-an-email\"")
                .replace("\"totalAmount\": 100", "\"totalAmount\": 0")
                .replace("http://localhost:8080/cancel", "ftp://example.com/cancel")
                .replace("\"quantity\": 2, \"currency\": \"usd\", \"productName\": \"Notebook\"",
                        "\"quantity\": 0, \"currency\": \"12\", \"productName\": \" \"")
                .replace("{\"quantity\": 1, \"currency\": \"usd\", \"productName\": \"Sample\", \"unitAmount\": 0}", "null");

        submit(invalid)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("10016"))
                .andExpect(jsonPath("$.errorMessage").value(allOf(
                        containsString("user.email:"),
                        containsString("payment.totalAmount:"),
                        containsString("payment.cancelUrl:"),
                        containsString("payment.lineItems[0].quantity:"),
                        containsString("payment.lineItems[0].currency:"),
                        containsString("payment.lineItems[0].productName:"),
                        containsString("payment.lineItems[1]:"),
                        not(containsString("not-an-email")))));
        verifyNoInteractions(paymentService);
    }

    @Test
    void rejectsUnreadableRequestBody() throws Exception {
        submit("{\"payment\":")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value("10004"));
        verifyNoInteractions(paymentService);
    }

    private ResultActions submit(String body) throws Exception {
        return mvc.perform(post("/v1/payments").contentType(MediaType.APPLICATION_JSON).content(body));
    }
}