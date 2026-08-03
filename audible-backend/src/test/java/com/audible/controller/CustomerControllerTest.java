package com.audible.controller;

import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.audible.dto.AuthResponseDto;
import com.audible.dto.ChangePasswordRequest;
import com.audible.dto.CustomerDto;
import com.audible.dto.ForgotPasswordRequest;
import com.audible.dto.LoginRequest;
import com.audible.dto.RegisterRequest;
import com.audible.service.CustomerService;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(CustomerController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("Customer Controller Tests")
class CustomerControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @MockitoBean
        private CustomerService customerService;

        @Autowired
        private ObjectMapper objectMapper;

        private RegisterRequest registerRequest;
        private LoginRequest loginRequest;
        private CustomerDto customerDto;
        private AuthResponseDto authResponseDto;

        @BeforeEach
        void setUp() {
                // Initialize test data
                registerRequest = new RegisterRequest();
                registerRequest.setEmail("test@example.com");
                registerRequest.setPassword("Test@123");
                registerRequest.setFullName("John Doe");
                registerRequest.setUsername("johndoe");
                registerRequest.setConfirmPassword("Test@123");

                loginRequest = new LoginRequest();
                loginRequest.setUsername("johndoe");
                loginRequest.setPassword("Test@123");

                customerDto = new CustomerDto();
                customerDto.setId(1L);
                customerDto.setEmail("test@example.com");
                customerDto.setFullName("John Doe");
                customerDto.setUsername("johndoe");

                authResponseDto = new AuthResponseDto();
                authResponseDto.setToken("mock-jwt-token");
                authResponseDto.setCustomer(customerDto);
        }

        @Test
        @DisplayName("Test POST /customer/register - Success")
        void testRegister_Success() throws Exception {
                // Given
                when(customerService.register(any(RegisterRequest.class))).thenReturn(customerDto);

                // When & Then
                mockMvc.perform(post("/customer/register").contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(registerRequest))).andExpect(status().isOk())
                                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(jsonPath("$.id", is(1)))
                                .andExpect(jsonPath("$.email", is("test@example.com")))
                                .andExpect(jsonPath("$.fullName", is("John Doe")))
                                .andExpect(jsonPath("$.username", is("johndoe")));

                verify(customerService, times(1)).register(any(RegisterRequest.class));
        }

        @Test
        @DisplayName("Test POST /customer/register - Duplicate Email")
        void testRegister_DuplicateEmail() throws Exception {
                // Given
                // CHANGED: Mocking AudibleException("error.duplicate.email")
                when(customerService.register(any(RegisterRequest.class)))
                                .thenThrow(new com.audible.exception.AudibleException("error.duplicate.email"));

                // When & Then
                // CHANGED: Expecting 4xx Client Error
                mockMvc.perform(post("/customer/register").contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(registerRequest)))
                                .andExpect(status().is4xxClientError());
        }

        @Test
        @DisplayName("Test POST /customer/register - Invalid Request (Missing Required Fields)")
        void testRegister_InvalidRequest() throws Exception {
                // Given
                RegisterRequest invalidRequest = new RegisterRequest();
                // Missing required fields

                // When & Then
                mockMvc.perform(post("/customer/register").contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(invalidRequest)))
                                .andExpect(status().is4xxClientError());
        }

        @Test
        @DisplayName("Test POST /customer/login - Success")
        void testLogin_Success() throws Exception {
                // Given
                when(customerService.login(any(LoginRequest.class))).thenReturn(authResponseDto);

                // When & Then
                mockMvc.perform(post("/customer/login").contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(loginRequest))).andExpect(status().isOk())
                                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(jsonPath("$.token", is("mock-jwt-token")))
                                .andExpect(jsonPath("$.customer.id", is(1)))
                                .andExpect(jsonPath("$.customer.email", is("test@example.com")));

                verify(customerService, times(1)).login(any(LoginRequest.class));
        }

        @Test
        @DisplayName("Test POST /customer/login - Invalid Credentials")
        void testLogin_InvalidCredentials() throws Exception {
                // Given
                // CHANGED: Mocking AudibleException("error.invalid.credentials")
                when(customerService.login(any(LoginRequest.class)))
                                .thenThrow(new com.audible.exception.AudibleException("error.invalid.credentials"));

                // When & Then
                // CHANGED: Expecting 4xx Client Error
                mockMvc.perform(post("/customer/login").contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(loginRequest)))
                                .andExpect(status().is4xxClientError());
        }

        @Test
        @DisplayName("Test POST /customer/login - Account Locked")
        void testLogin_AccountLocked() throws Exception {
                // Given
                // CHANGED: Mocking AudibleException("error.account.locked")
                when(customerService.login(any(LoginRequest.class)))
                                .thenThrow(new com.audible.exception.AudibleException("error.account.locked"));

                // When & Then
                // CHANGED: Expecting 4xx Client Error
                mockMvc.perform(post("/customer/login").contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(loginRequest)))
                                .andExpect(status().is4xxClientError());
        }

        @Test
        @DisplayName("Test GET /customer/view-profile/{customerId} - Success")
        void testViewProfile_Success() throws Exception {
                // Given
                Long customerId = 1L;
                when(customerService.viewProfile(customerId)).thenReturn(customerDto);

                // When & Then
                mockMvc.perform(get("/customer/view-profile/{customerId}", customerId)
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(jsonPath("$.id", is(1)))
                                .andExpect(jsonPath("$.email", is("test@example.com")));

                verify(customerService, times(1)).viewProfile(customerId);
        }

        @Test
        @DisplayName("Test GET /customer/view-profile/{customerId} - Customer Not Found")
        void testViewProfile_NotFound() throws Exception {
                // Given
                Long invalidCustomerId = 999L;
                // CHANGED: Mocking AudibleException("error.customer.notfound")
                when(customerService.viewProfile(invalidCustomerId))
                                .thenThrow(new com.audible.exception.AudibleException("error.customer.notfound"));

                // When & Then
                // CHANGED: Expecting 4xx Client Error
                mockMvc.perform(
                                get("/customer/view-profile/{customerId}", invalidCustomerId)
                                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().is4xxClientError());
        }

        @Test
        @DisplayName("Test PUT /customer/change-password - Success")
        void testChangePassword_Success() throws Exception {
                // Given
                ChangePasswordRequest changePasswordRequest = new ChangePasswordRequest();
                changePasswordRequest.setEmail("test@example.com");
                changePasswordRequest.setUsername("johndoe");
                changePasswordRequest.setOldPassword("Test@123");
                changePasswordRequest.setNewPassword("NewTest@123");
                changePasswordRequest.setConfirmPassword("NewTest@123");

                doNothing().when(customerService).changePassword(any(ChangePasswordRequest.class));

                // When & Then
                mockMvc.perform(put("/customer/change-password").contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(changePasswordRequest)))
                                .andExpect(status().isOk());

                verify(customerService, times(1)).changePassword(any(ChangePasswordRequest.class));
        }

        @Test
        @DisplayName("Test PUT /customer/change-password - Wrong Old Password")
        void testChangePassword_WrongOldPassword() throws Exception {
                // Given
                ChangePasswordRequest changePasswordRequest = new ChangePasswordRequest();
                changePasswordRequest.setEmail("test@example.com");
                changePasswordRequest.setUsername("johndoe");
                changePasswordRequest.setOldPassword("WrongPassword");
                changePasswordRequest.setNewPassword("NewTest@123");
                changePasswordRequest.setConfirmPassword("NewTest@123");

                // CHANGED: Mocking AudibleException("error.old.password.incorrect")
                doThrow(new com.audible.exception.AudibleException("error.old.password.incorrect"))
                                .when(customerService)
                                .changePassword(any(ChangePasswordRequest.class));

                // When & Then
                // CHANGED: Expecting 4xx Client Error
                mockMvc.perform(put("/customer/change-password").contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(changePasswordRequest)))
                                .andExpect(status().is4xxClientError());
        }

        @Test
        @DisplayName("Test PUT /customer/forgot-password - Success")
        void testForgotPassword_Success() throws Exception {
                // Given
                ForgotPasswordRequest forgotPasswordRequest = new ForgotPasswordRequest();
                forgotPasswordRequest.setEmail("test@example.com");
                forgotPasswordRequest.setNewPassword("NewPassword@123");
                forgotPasswordRequest.setFullName("John Doe");
                forgotPasswordRequest.setUsername("johndoe");

                doNothing().when(customerService).forgotPassword(any(ForgotPasswordRequest.class));

                // When & Then
                mockMvc.perform(put("/customer/forgot-password").contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(forgotPasswordRequest)))
                                .andExpect(status().isOk());

                verify(customerService, times(1)).forgotPassword(any(ForgotPasswordRequest.class));
        }

        @Test
        @DisplayName("Test PUT /customer/forgot-password - Email Not Found")
        void testForgotPassword_EmailNotFound() throws Exception {
                // Given
                ForgotPasswordRequest forgotPasswordRequest = new ForgotPasswordRequest();
                forgotPasswordRequest.setEmail("nonexistent@example.com");
                forgotPasswordRequest.setNewPassword("NewPassword@123");
                forgotPasswordRequest.setFullName("John Doe");
                forgotPasswordRequest.setUsername("johndoe");

                // CHANGED: Mocking AudibleException("error.customer.notfound")
                doThrow(new com.audible.exception.AudibleException("error.customer.notfound")).when(customerService)
                                .forgotPassword(any(ForgotPasswordRequest.class));

                // When & Then
                // CHANGED: Expecting 4xx Client Error
                mockMvc.perform(put("/customer/forgot-password").contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(forgotPasswordRequest)))
                                .andExpect(status().is4xxClientError());
        }
}
