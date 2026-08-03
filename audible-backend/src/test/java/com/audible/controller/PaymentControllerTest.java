package com.audible.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.audible.dto.AudiobookDto;
import com.audible.dto.PaymentCardDto;
import com.audible.dto.PaymentRequestDto;
import com.audible.service.LibraryService;
import com.audible.service.PaymentService;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(PaymentController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("Payment Controller Tests")
class PaymentControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @MockitoBean
        private PaymentService paymentService;

        @MockitoBean
        private LibraryService libraryService;

        @Autowired
        private ObjectMapper objectMapper;

        private PaymentRequestDto paymentRequest;
        private PaymentCardDto paymentCard1;
        private PaymentCardDto paymentCard2;
        private List<PaymentCardDto> paymentCards;
        private AudiobookDto audiobook1;
        private List<AudiobookDto> audiobooks;

        @BeforeEach
        void setUp() {
                // Initialize test data
                paymentRequest = new PaymentRequestDto();
                paymentRequest.setCardToken("token-1234567890123456");
                paymentRequest.setCvv(123);

                paymentCard1 = createPaymentCardDto(1L, "****1234", "Visa");
                paymentCard2 = createPaymentCardDto(2L, "****5678", "MasterCard");
                paymentCards = Arrays.asList(paymentCard1, paymentCard2);

                audiobook1 = createAudiobookDto(1L, "The Great Gatsby", 19.99);
                audiobooks = Arrays.asList(audiobook1);
        }

        @Test
        @DisplayName("Test POST /payment/pay/{customerId}/{amount} - Success")
        void testPay_Success() throws Exception {
                // Given
                Long customerId = 1L;
                BigDecimal amount = BigDecimal.valueOf(19.99);
                Long transactionId = 100L;

                when(paymentService.makePayment(any(PaymentRequestDto.class))).thenReturn(transactionId);

                // When & Then
                mockMvc.perform(post("/payment/pay/{customerId}/{amount}", customerId, amount)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(paymentRequest)))
                                .andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(jsonPath("$", is(100)));

                verify(paymentService, times(1)).makePayment(any(PaymentRequestDto.class));
        }

        @Test
        @DisplayName("Test POST /payment/pay/{customerId}/{amount} - Insufficient Funds")
        void testPay_InsufficientFunds() throws Exception {
                // Given
                Long customerId = 1L;
                BigDecimal amount = BigDecimal.valueOf(19.99);

                // CHANGED: Mocking AudibleException("error.payment.insufficient.funds")
                when(paymentService.makePayment(any(PaymentRequestDto.class)))
                                .thenThrow(new com.audible.exception.AudibleException(
                                                "error.payment.insufficient.funds"));

                // When & Then
                // CHANGED: Expecting 4xx Client Error
                mockMvc.perform(post("/payment/pay/{customerId}/{amount}", customerId, amount)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(paymentRequest)))
                                .andExpect(status().is4xxClientError());
        }

        @Test
        @DisplayName("Test POST /payment/pay/{customerId}/{amount} - Invalid Card")
        void testPay_InvalidCard() throws Exception {
                // Given
                Long customerId = 1L;
                BigDecimal amount = BigDecimal.valueOf(19.99);

                // CHANGED: Mocking AudibleException("error.payment.invalid.card")
                when(paymentService.makePayment(any(PaymentRequestDto.class)))
                                .thenThrow(new com.audible.exception.AudibleException("error.payment.invalid.card"));

                // When & Then
                // CHANGED: Expecting 4xx Client Error
                mockMvc.perform(post("/payment/pay/{customerId}/{amount}", customerId, amount)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(paymentRequest)))
                                .andExpect(status().is4xxClientError());
        }

        @Test
        @DisplayName("Test GET /payment/viewcards/{customerId} - Success")
        void testViewCards_Success() throws Exception {
                // Given
                Long customerId = 1L;
                when(paymentService.listCards(customerId)).thenReturn(paymentCards);

                // When & Then
                mockMvc.perform(get("/payment/viewcards/{customerId}", customerId)
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(jsonPath("$", hasSize(2))).andExpect(jsonPath("$[0].id", is(1)))
                                .andExpect(jsonPath("$[0].cardType", is("Visa"))).andExpect(jsonPath("$[1].id", is(2)))
                                .andExpect(jsonPath("$[1].cardType", is("MasterCard")));

                verify(paymentService, times(1)).listCards(customerId);
        }

        @Test
        @DisplayName("Test GET /payment/viewcards/{customerId} - No Cards")
        void testViewCards_NoCards() throws Exception {
                // Given
                Long customerId = 1L;
                when(paymentService.listCards(customerId)).thenReturn(Collections.emptyList());

                // When & Then
                mockMvc.perform(get("/payment/viewcards/{customerId}", customerId)
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(jsonPath("$", hasSize(0)));
        }

        @Test
        @DisplayName("Test GET /payment/viewcards/{customerId} - Customer Not Found")
        void testViewCards_CustomerNotFound() throws Exception {
                // Given
                Long invalidCustomerId = 999L;
                // CHANGED: Mocking AudibleException("error.customer.notfound")
                when(paymentService.listCards(invalidCustomerId))
                                .thenThrow(new com.audible.exception.AudibleException("error.customer.notfound"));

                // When & Then
                // CHANGED: Expecting 4xx Client Error
                mockMvc.perform(
                                get("/payment/viewcards/{customerId}", invalidCustomerId)
                                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().is4xxClientError());
        }

        @Test
        @DisplayName("Test POST /payment/addcard/{customerId} - Success")
        void testAddCard_Success() throws Exception {
                // Given
                Long customerId = 1L;
                when(paymentService.addCard(any(PaymentCardDto.class), eq(customerId))).thenReturn(paymentCard1);

                // When & Then
                mockMvc.perform(post("/payment/addcard/{customerId}", customerId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(paymentCard1))).andExpect(status().isOk())
                                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(jsonPath("$.id", is(1)))
                                .andExpect(jsonPath("$.cardType", is("Visa")));

                verify(paymentService, times(1)).addCard(any(PaymentCardDto.class), eq(customerId));
        }

        @Test
        @DisplayName("Test POST /payment/addcard/{customerId} - Duplicate Card")
        void testAddCard_DuplicateCard() throws Exception {
                // Given
                Long customerId = 1L;
                // CHANGED: Mocking AudibleException("error.duplicate.resource")
                when(paymentService.addCard(any(PaymentCardDto.class), eq(customerId)))
                                .thenThrow(new com.audible.exception.AudibleException("error.duplicate.resource"));

                // When & Then
                // CHANGED: Expecting 4xx Client Error
                mockMvc.perform(post("/payment/addcard/{customerId}", customerId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(paymentCard1)))
                                .andExpect(status().is4xxClientError());
        }

        @Test
        @DisplayName("Test GET /payment/ordered-audiobooks/{customerId} - Success")
        void testOrderedAudiobooks_Success() throws Exception {
                // Given
                Long customerId = 1L;
                when(libraryService.viewLibrary(customerId)).thenReturn(audiobooks);

                // When & Then
                mockMvc.perform(
                                get("/payment/ordered-audiobooks/{customerId}", customerId)
                                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(jsonPath("$", hasSize(1))).andExpect(jsonPath("$[0].id", is(1)))
                                .andExpect(jsonPath("$[0].title", is("The Great Gatsby")));

                verify(libraryService, times(1)).viewLibrary(customerId);
        }

        @Test
        @DisplayName("Test GET /payment/ordered-audiobooks/{customerId} - No Orders")
        void testOrderedAudiobooks_NoOrders() throws Exception {
                // Given
                Long customerId = 1L;
                when(libraryService.viewLibrary(customerId)).thenReturn(Collections.emptyList());

                // When & Then
                mockMvc.perform(
                                get("/payment/ordered-audiobooks/{customerId}", customerId)
                                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(jsonPath("$", hasSize(0)));
        }

        @Test
        @DisplayName("Test POST /payment/discounted-price/{customerId} - Success")
        void testDiscountedPrice_Success() throws Exception {
                // Given
                Long customerId = 1L;
                BigDecimal originalPrice = BigDecimal.valueOf(100.00);
                BigDecimal discountedPrice = BigDecimal.valueOf(80.00);

                paymentRequest.setAmount(originalPrice);

                when(paymentService.calculateDiscountedPrice(eq(customerId), any(BigDecimal.class)))
                                .thenReturn(discountedPrice);

                // When & Then
                mockMvc.perform(post("/payment/discounted-price/{customerId}", customerId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(paymentRequest)))
                                .andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(jsonPath("$", is(80.00)));

                verify(paymentService, times(1)).calculateDiscountedPrice(eq(customerId), any(BigDecimal.class));
        }

        @Test
        @DisplayName("Test POST /payment/discounted-price/{customerId} - No Discount")
        void testDiscountedPrice_NoDiscount() throws Exception {
                // Given
                Long customerId = 1L;
                BigDecimal originalPrice = BigDecimal.valueOf(100.00);

                paymentRequest.setAmount(originalPrice);

                when(paymentService.calculateDiscountedPrice(eq(customerId), any(BigDecimal.class)))
                                .thenReturn(originalPrice);

                // When & Then
                mockMvc.perform(post("/payment/discounted-price/{customerId}", customerId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(paymentRequest)))
                                .andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(jsonPath("$", is(100.00)));
        }

        @Test
        @DisplayName("Test POST /payment/pay/{customerId}/{amount} - Missing CVV")
        void testPay_MissingCVV() throws Exception {
                // Given
                Long customerId = 1L;
                BigDecimal amount = BigDecimal.valueOf(19.99);

                PaymentRequestDto requestWithoutCvv = new PaymentRequestDto();
                requestWithoutCvv.setCardToken("token-1234567890123456");
                requestWithoutCvv.setCvv(null);

                when(paymentService.makePayment(any(PaymentRequestDto.class)))
                                .thenThrow(new com.audible.exception.AudibleException("error.payment.cvv.required"));

                // When & Then
                mockMvc.perform(post("/payment/pay/{customerId}/{amount}", customerId, amount)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(requestWithoutCvv)))
                                .andExpect(status().is4xxClientError());
        }

        @Test
        @DisplayName("Test POST /payment/pay/{customerId}/{amount} - Invalid CVV Length")
        void testPay_InvalidCVVLength() throws Exception {
                // Given
                Long customerId = 1L;
                BigDecimal amount = BigDecimal.valueOf(19.99);

                PaymentRequestDto requestWithInvalidCvv = new PaymentRequestDto();
                requestWithInvalidCvv.setCardToken("token-1234567890123456");
                requestWithInvalidCvv.setCvv(12); // Too short

                when(paymentService.makePayment(any(PaymentRequestDto.class)))
                                .thenThrow(new com.audible.exception.AudibleException("error.payment.cvv.invalid"));

                // When & Then
                mockMvc.perform(post("/payment/pay/{customerId}/{amount}", customerId, amount)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(requestWithInvalidCvv)))
                                .andExpect(status().is4xxClientError());
        }

        @Test
        @DisplayName("Test POST /payment/pay/{customerId}/{amount} - Missing Card Token")
        void testPay_MissingCardToken() throws Exception {
                // Given
                Long customerId = 1L;
                BigDecimal amount = BigDecimal.valueOf(19.99);

                PaymentRequestDto requestWithoutToken = new PaymentRequestDto();
                requestWithoutToken.setCardToken(null);
                requestWithoutToken.setCvv(123);

                when(paymentService.makePayment(any(PaymentRequestDto.class)))
                                .thenThrow(new com.audible.exception.AudibleException("error.payment.card.required"));

                // When & Then
                mockMvc.perform(post("/payment/pay/{customerId}/{amount}", customerId, amount)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(requestWithoutToken)))
                                .andExpect(status().is4xxClientError());
        }

        @Test
        @DisplayName("Test POST /payment/pay/{customerId}/{amount} - Card Not Found")
        void testPay_CardNotFound() throws Exception {
                // Given
                Long customerId = 1L;
                BigDecimal amount = BigDecimal.valueOf(19.99);

                when(paymentService.makePayment(any(PaymentRequestDto.class)))
                                .thenThrow(new com.audible.exception.AudibleException("error.payment.card.notfound"));

                // When & Then
                mockMvc.perform(post("/payment/pay/{customerId}/{amount}", customerId, amount)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(paymentRequest)))
                                .andExpect(status().is4xxClientError());
        }

        @Test
        @DisplayName("Test POST /payment/pay/{customerId}/{amount} - Expired Card")
        void testPay_ExpiredCard() throws Exception {
                // Given
                Long customerId = 1L;
                BigDecimal amount = BigDecimal.valueOf(19.99);

                when(paymentService.makePayment(any(PaymentRequestDto.class)))
                                .thenThrow(new com.audible.exception.AudibleException("error.payment.card.expired"));

                // When & Then
                mockMvc.perform(post("/payment/pay/{customerId}/{amount}", customerId, amount)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(paymentRequest)))
                                .andExpect(status().is4xxClientError());
        }

        // Helper methods
        private PaymentCardDto createPaymentCardDto(Long id, String maskedPan, String cardType) {
                PaymentCardDto dto = new PaymentCardDto();
                dto.setId(id);
                dto.setMaskedPan(maskedPan);
                dto.setCardType(cardType);
                return dto;
        }

        private AudiobookDto createAudiobookDto(Long id, String title, Double price) {
                AudiobookDto dto = new AudiobookDto();
                dto.setId(id);
                dto.setTitle(title);
                dto.setPrice(price);
                return dto;
        }
}
