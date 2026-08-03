package com.audible.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.Arrays;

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
import com.audible.dto.CartDto;
import com.audible.dto.CartItemDto;
import com.audible.service.CartService;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(CartController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("Cart Controller Tests")
class CartControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CartService cartService;

    @Autowired
    private ObjectMapper objectMapper;

    private CartDto cartDto;
    private CartItemDto cartItem1;
    private CartItemDto cartItem2;

    @BeforeEach
    void setUp() {
        // Initialize test data
        cartItem1 = createCartItemDto(1L, "The Great Gatsby", 19.99);
        cartItem2 = createCartItemDto(2L, "1984", 24.99);

        cartDto = new CartDto();
        cartDto.setCartId(1L);
        cartDto.setItems(new ArrayList<>(Arrays.asList(cartItem1, cartItem2)));
        cartDto.setTotal(44.98);
    }

    @Test
    @DisplayName("Test POST /cart/addtocart/{customerId}/{audioId} - Success")
    void testAddToCart_Success() throws Exception {
        // Given
        Long customerId = 100L;
        Long audioId = 1L;
        when(cartService.addToCart(customerId, audioId)).thenReturn(cartDto);

        // When & Then
        mockMvc.perform(post("/cart/addtocart/{customerId}/{audioId}", customerId, audioId)
                .contentType(MediaType.APPLICATION_JSON)).andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON)).andExpect(jsonPath("$.cartId", is(1)))
                .andExpect(jsonPath("$.items", hasSize(2)));

        verify(cartService, times(1)).addToCart(customerId, audioId);
    }

    @Test
    @DisplayName("Test POST /cart/addtocart/{customerId}/{audioId} - Invalid Customer")
    void testAddToCart_InvalidCustomer() throws Exception {
        // Given
        Long invalidCustomerId = 999L;
        Long audioId = 1L;
        // CHANGED: Mocking AudibleException("error.customer.notfound")
        when(cartService.addToCart(invalidCustomerId, audioId))
                .thenThrow(new com.audible.exception.AudibleException("error.customer.notfound"));

        // When & Then
        // CHANGED: Expecting 4xx Client Error
        mockMvc.perform(post("/cart/addtocart/{customerId}/{audioId}", invalidCustomerId, audioId)
                .contentType(MediaType.APPLICATION_JSON)).andExpect(status().is4xxClientError());
    }

    @Test
    @DisplayName("Test GET /cart/viewcart/{customerId} - Success")
    void testViewCart_Success() throws Exception {
        // Given
        Long customerId = 100L;
        when(cartService.viewCart(customerId)).thenReturn(cartDto);

        // When & Then
        mockMvc.perform(get("/cart/viewcart/{customerId}", customerId).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.cartId", is(1))).andExpect(jsonPath("$.items", hasSize(2)))
                .andExpect(jsonPath("$.total", is(44.98)));

        verify(cartService, times(1)).viewCart(customerId);
    }

    @Test
    @DisplayName("Test GET /cart/viewcart/{customerId} - Empty Cart")
    void testViewCart_EmptyCart() throws Exception {
        // Given
        Long customerId = 100L;
        CartDto emptyCart = new CartDto();
        emptyCart.setCartId(1L);
        emptyCart.setItems(new ArrayList<>());
        emptyCart.setTotal(0.0);

        when(cartService.viewCart(customerId)).thenReturn(emptyCart);

        // When & Then
        mockMvc.perform(get("/cart/viewcart/{customerId}", customerId).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.items", hasSize(0))).andExpect(jsonPath("$.total", is(0.0)));
    }

    @Test
    @DisplayName("Test DELETE /cart/delete/{customerId}/{audioId} - Success")
    void testDeleteItem_Success() throws Exception {
        // Given
        Long customerId = 100L;
        Long audioId = 1L;
        CartDto updatedCart = new CartDto();
        updatedCart.setCartId(1L);
        updatedCart.setItems(Arrays.asList(cartItem2)); // Only one item left
        updatedCart.setTotal(24.99);

        when(cartService.removeFromCart(customerId, audioId)).thenReturn(updatedCart);

        // When & Then
        mockMvc.perform(delete("/cart/delete/{customerId}/{audioId}", customerId, audioId)
                .contentType(MediaType.APPLICATION_JSON)).andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON)).andExpect(jsonPath("$.items", hasSize(1)))
                .andExpect(jsonPath("$.total", is(24.99)));

        verify(cartService, times(1)).removeFromCart(customerId, audioId);
    }

    @Test
    @DisplayName("Test DELETE /cart/delete/{customerId}/{audioId} - Item Not in Cart")
    void testDeleteItem_NotFound() throws Exception {
        // Given
        Long customerId = 100L;
        Long audioId = 999L;
        // CHANGED: Mocking AudibleException("error.cart.item.notfound")
        when(cartService.removeFromCart(customerId, audioId))
                .thenThrow(new com.audible.exception.AudibleException("error.cart.item.notfound"));

        // When & Then
        // CHANGED: Expecting 4xx Client Error
        mockMvc.perform(delete("/cart/delete/{customerId}/{audioId}", customerId, audioId)
                .contentType(MediaType.APPLICATION_JSON)).andExpect(status().is4xxClientError());
    }

    @Test
    @DisplayName("Test DELETE /cart/clear/{customerId} - Success")
    void testClearCart_Success() throws Exception {
        // Given
        Long customerId = 100L;
        doNothing().when(cartService).clearCart(customerId);

        // When & Then
        mockMvc.perform(delete("/cart/clear/{customerId}", customerId).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());

        verify(cartService, times(1)).clearCart(customerId);
    }

    @Test
    @DisplayName("Test DELETE /cart/clear/{customerId} - Customer Not Found")
    void testClearCart_CustomerNotFound() throws Exception {
        // Given
        Long invalidCustomerId = 999L;
        // CHANGED: Mocking AudibleException("error.customer.notfound")
        doThrow(new com.audible.exception.AudibleException("error.customer.notfound")).when(cartService)
                .clearCart(invalidCustomerId);

        // When & Then
        // CHANGED: Expecting 4xx Client Error
        mockMvc.perform(delete("/cart/clear/{customerId}", invalidCustomerId).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is4xxClientError());
    }

    // Helper method to create CartItemDto
    private CartItemDto createCartItemDto(Long audioId, String title, Double price) {
        AudiobookDto audiobook = new AudiobookDto();
        audiobook.setId(audioId);
        audiobook.setTitle(title);
        audiobook.setPrice(price);

        CartItemDto dto = new CartItemDto();
        dto.setId(audioId);
        dto.setAudiobook(audiobook);
        dto.setPriceSnapshot(price);
        return dto;
    }
}
