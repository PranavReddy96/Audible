package com.audible.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
import com.audible.service.AudiobookService;
import com.audible.utility.ExceptionControllerAdvice;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(controllers = { AudiobookController.class, ExceptionControllerAdvice.class })
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("Audiobook Controller Tests")
class AudiobookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AudiobookService audiobookService;

    @Autowired
    private ObjectMapper objectMapper;

    private AudiobookDto audiobook1;
    private AudiobookDto audiobook2;
    private List<AudiobookDto> audiobookList;

    @BeforeEach
    void setUp() {
        // Initialize test data
        audiobook1 = createAudiobookDto(1L, "The Great Gatsby", "F. Scott Fitzgerald", 19.99, "Classic Literature");
        audiobook2 = createAudiobookDto(2L, "1984", "George Orwell", 24.99, "Dystopian Fiction");
        audiobookList = Arrays.asList(audiobook1, audiobook2);
    }

    @Test
    @DisplayName("Test GET /audiobook/all-audiobooks - Success")
    void testFindAll_Success() throws Exception {
        // Given
        when(audiobookService.findAll()).thenReturn(audiobookList);

        // When & Then
        mockMvc.perform(get("/audiobook/all-audiobooks").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2))).andExpect(jsonPath("$[0].id", is(1)))
                .andExpect(jsonPath("$[0].title", is("The Great Gatsby"))).andExpect(jsonPath("$[1].id", is(2)))
                .andExpect(jsonPath("$[1].title", is("1984")));
    }

    @Test
    @DisplayName("Test GET /audiobook/all-audiobooks - Empty List")
    void testFindAll_EmptyList() throws Exception {
        // Given
        when(audiobookService.findAll()).thenReturn(Collections.emptyList());

        // When & Then
        mockMvc.perform(get("/audiobook/all-audiobooks").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("Test GET /audiobook/view-audio/{audioId} - Success")
    void testFindById_Success() throws Exception {
        // Given
        Long audioId = 1L;
        when(audiobookService.findById(audioId)).thenReturn(audiobook1);

        // When & Then
        mockMvc.perform(get("/audiobook/view-audio/{audioId}", audioId).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(1))).andExpect(jsonPath("$.title", is("The Great Gatsby")))
                .andExpect(jsonPath("$.author", is("F. Scott Fitzgerald")));
    }

    @Test
    @DisplayName("Test GET /audiobook/view-audio/{audioId} - Not Found")
    void testFindById_NotFound() throws Exception {
        // Given
        Long invalidId = 999L;
        // CHANGED: Mocking service to throw AudibleException instead of
        // RuntimeException
        // to match the actual service implementation
        when(audiobookService.findById(invalidId))
                .thenThrow(new com.audible.exception.AudibleException("error.audiobook.notfound"));

        // When & Then
        // CHANGED: Expecting 4xx Client Error (400 Bad Request) as handled by
        // GlobalExceptionHandler
        mockMvc.perform(get("/audiobook/view-audio/{audioId}", invalidId).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is4xxClientError());
    }

    @Test
    @DisplayName("Test GET /audiobook/search - Success with Results")
    void testSearch_SuccessWithResults() throws Exception {
        // Given
        String query = "Great";
        when(audiobookService.search(query)).thenReturn(Arrays.asList(audiobook1));

        // When & Then
        mockMvc.perform(get("/audiobook/search").param("query", query).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(1))).andExpect(jsonPath("$[0].title", is("The Great Gatsby")));
    }

    @Test
    @DisplayName("Test GET /audiobook/search - No Results")
    void testSearch_NoResults() throws Exception {
        // Given
        String query = "NonExistentBook";
        when(audiobookService.search(query)).thenReturn(Collections.emptyList());

        // When & Then
        mockMvc.perform(get("/audiobook/search").param("query", query).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("Test GET /audiobook/search - Empty Query")
    void testSearch_EmptyQuery() throws Exception {
        // When & Then
        mockMvc.perform(get("/audiobook/search").param("query", "").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is4xxClientError());
    }

    @Test
    @DisplayName("Test GET /audiobook/search - Multiple Results")
    void testSearch_MultipleResults() throws Exception {
        // Given
        String query = "Fiction";
        when(audiobookService.search(query)).thenReturn(audiobookList);

        // When & Then
        mockMvc.perform(get("/audiobook/search").param("query", query).contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)));
    }

    // Helper method to create AudiobookDto
    private AudiobookDto createAudiobookDto(Long id, String title, String author, Double price, String genre) {
        AudiobookDto dto = new AudiobookDto();
        dto.setId(id);
        dto.setTitle(title);
        dto.setAuthor(author);
        dto.setPrice(price);
        dto.setDescription(genre);
        return dto;
    }
}
