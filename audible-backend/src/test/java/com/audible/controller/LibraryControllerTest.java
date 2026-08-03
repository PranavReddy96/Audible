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
import com.audible.service.LibraryService;

@WebMvcTest(LibraryController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("Library Controller Tests")
class LibraryControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @MockitoBean
        private LibraryService libraryService;

        private AudiobookDto audiobook1;
        private AudiobookDto audiobook2;
        private List<AudiobookDto> libraryBooks;

        @BeforeEach
        void setUp() {
                // Initialize test data
                audiobook1 = createAudiobookDto(1L, "The Great Gatsby", "F. Scott Fitzgerald", 19.99);
                audiobook2 = createAudiobookDto(2L, "1984", "George Orwell", 24.99);
                libraryBooks = Arrays.asList(audiobook1, audiobook2);
        }

        @Test
        @DisplayName("Test GET /library/{customerId} - Success with Books")
        void testViewLibrary_Success() throws Exception {
                // Given
                Long customerId = 1L;
                when(libraryService.viewLibrary(customerId)).thenReturn(libraryBooks);

                // When & Then
                mockMvc.perform(get("/library/{customerId}", customerId).contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(jsonPath("$", hasSize(2))).andExpect(jsonPath("$[0].id", is(1)))
                                .andExpect(jsonPath("$[0].title", is("The Great Gatsby")))
                                .andExpect(jsonPath("$[1].id", is(2)))
                                .andExpect(jsonPath("$[1].title", is("1984")));

                verify(libraryService, times(1)).viewLibrary(customerId);
        }

        @Test
        @DisplayName("Test GET /library/{customerId} - Empty Library")
        void testViewLibrary_EmptyLibrary() throws Exception {
                // Given
                Long customerId = 1L;
                when(libraryService.viewLibrary(customerId)).thenReturn(Collections.emptyList());

                // When & Then
                mockMvc.perform(get("/library/{customerId}", customerId).contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(jsonPath("$", hasSize(0)));
        }

        @Test
        @DisplayName("Test GET /library/{customerId} - Customer Not Found")
        void testViewLibrary_CustomerNotFound() throws Exception {
                // Given
                Long invalidCustomerId = 999L;
                // CHANGED: Mocking AudibleException("error.customer.notfound")
                when(libraryService.viewLibrary(invalidCustomerId))
                                .thenThrow(new com.audible.exception.AudibleException("error.customer.notfound"));

                // When & Then
                // CHANGED: Expecting 4xx Client Error
                mockMvc.perform(get("/library/{customerId}", invalidCustomerId).contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().is4xxClientError());
        }

        @Test
        @DisplayName("Test POST /library/add/{customerId}/{audioId} - Success")
        void testAddToLibrary_Success() throws Exception {
                // Given
                Long customerId = 1L;
                Long audioId = 1L;
                doNothing().when(libraryService).addToLibrary(customerId, audioId);

                // When & Then
                mockMvc.perform(post("/library/add/{customerId}/{audioId}", customerId, audioId)
                                .contentType(MediaType.APPLICATION_JSON)).andExpect(status().isOk());

                verify(libraryService, times(1)).addToLibrary(customerId, audioId);
        }

        @Test
        @DisplayName("Test POST /library/add/{customerId}/{audioId} - Audiobook Already in Library")
        void testAddToLibrary_AlreadyExists() throws Exception {
                // Given
                Long customerId = 1L;
                Long audioId = 1L;
                // CHANGED: Mocking AudibleException("error.duplicate.audiobook.library")
                doThrow(new com.audible.exception.AudibleException("error.duplicate.audiobook.library"))
                                .when(libraryService)
                                .addToLibrary(customerId, audioId);

                // When & Then
                // CHANGED: Expecting 4xx Client Error
                mockMvc.perform(post("/library/add/{customerId}/{audioId}", customerId, audioId)
                                .contentType(MediaType.APPLICATION_JSON)).andExpect(status().is4xxClientError());
        }

        @Test
        @DisplayName("Test POST /library/add/{customerId}/{audioId} - Invalid Audiobook")
        void testAddToLibrary_InvalidAudiobook() throws Exception {
                // Given
                Long customerId = 1L;
                Long invalidAudioId = 999L;
                // CHANGED: Mocking AudibleException("error.audiobook.notfound")
                doThrow(new com.audible.exception.AudibleException("error.audiobook.notfound")).when(libraryService)
                                .addToLibrary(customerId,
                                                invalidAudioId);

                // When & Then
                // CHANGED: Expecting 4xx Client Error
                mockMvc.perform(post("/library/add/{customerId}/{audioId}", customerId, invalidAudioId)
                                .contentType(MediaType.APPLICATION_JSON)).andExpect(status().is4xxClientError());
        }

        @Test
        @DisplayName("Test POST /library/add-cart/{customerId} - Success")
        void testAddCartToLibrary_Success() throws Exception {
                // Given
                Long customerId = 1L;
                doNothing().when(libraryService).addCartItemsToLibrary(customerId);

                // When & Then
                mockMvc.perform(post("/library/add-cart/{customerId}", customerId)
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk());

                verify(libraryService, times(1)).addCartItemsToLibrary(customerId);
        }

        @Test
        @DisplayName("Test POST /library/add-cart/{customerId} - Empty Cart")
        void testAddCartToLibrary_EmptyCart() throws Exception {
                // Given
                Long customerId = 1L;
                // CHANGED: Mocking AudibleException("error.cart.empty")
                doThrow(new com.audible.exception.AudibleException("error.cart.empty")).when(libraryService)
                                .addCartItemsToLibrary(customerId);

                // When & Then
                // CHANGED: Expecting 4xx Client Error
                mockMvc.perform(post("/library/add-cart/{customerId}", customerId)
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().is4xxClientError());
        }

        @Test
        @DisplayName("Test POST /library/add-cart/{customerId} - Customer Not Found")
        void testAddCartToLibrary_CustomerNotFound() throws Exception {
                // Given
                Long invalidCustomerId = 999L;
                // CHANGED: Mocking AudibleException("error.customer.notfound")
                doThrow(new com.audible.exception.AudibleException("error.customer.notfound")).when(libraryService)
                                .addCartItemsToLibrary(invalidCustomerId);

                // When & Then
                // CHANGED: Expecting 4xx Client Error
                mockMvc.perform(
                                post("/library/add-cart/{customerId}", invalidCustomerId)
                                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().is4xxClientError());
        }

        @Test
        @DisplayName("Test DELETE /library/delete/{customerId}/{audioId} - Success")
        void testRemoveFromLibrary_Success() throws Exception {
                // Given
                Long customerId = 1L;
                Long audioId = 1L;
                doNothing().when(libraryService).removeFromLibrary(customerId, audioId);

                // When & Then
                mockMvc.perform(delete("/library/delete/{customerId}/{audioId}", customerId, audioId)
                                .contentType(MediaType.APPLICATION_JSON)).andExpect(status().isNoContent());

                verify(libraryService, times(1)).removeFromLibrary(customerId, audioId);
        }

        @Test
        @DisplayName("Test DELETE /library/delete/{customerId}/{audioId} - Audiobook Not in Library")
        void testRemoveFromLibrary_NotFound() throws Exception {
                // Given
                Long customerId = 1L;
                Long audioId = 999L;
                // CHANGED: Mocking AudibleException("error.library.item.notfound")
                doThrow(new com.audible.exception.AudibleException("error.library.item.notfound")).when(libraryService)
                                .removeFromLibrary(customerId, audioId);

                // When & Then
                // CHANGED: Expecting 4xx Client Error
                mockMvc.perform(delete("/library/delete/{customerId}/{audioId}", customerId, audioId)
                                .contentType(MediaType.APPLICATION_JSON)).andExpect(status().is4xxClientError());
        }

        @Test
        @DisplayName("Test DELETE /library/delete/{customerId}/{audioId} - Customer Not Found")
        void testRemoveFromLibrary_CustomerNotFound() throws Exception {
                // Given
                Long invalidCustomerId = 999L;
                Long audioId = 1L;
                // CHANGED: Mocking AudibleException("error.customer.notfound")
                doThrow(new com.audible.exception.AudibleException("error.customer.notfound")).when(libraryService)
                                .removeFromLibrary(
                                                invalidCustomerId,
                                                audioId);

                // When & Then
                // CHANGED: Expecting 4xx Client Error
                mockMvc.perform(delete("/library/delete/{customerId}/{audioId}", invalidCustomerId, audioId)
                                .contentType(MediaType.APPLICATION_JSON)).andExpect(status().is4xxClientError());
        }

        // Helper method to create AudiobookDto
        private AudiobookDto createAudiobookDto(Long id, String title, String author, Double price) {
                AudiobookDto dto = new AudiobookDto();
                dto.setId(id);
                dto.setTitle(title);
                dto.setAuthor(author);
                dto.setPrice(price);
                return dto;
        }
}
