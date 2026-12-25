package com.cityevents.category.controller;

import com.cityevents.category.dto.request.CreateCategoryRequest;
import com.cityevents.category.dto.response.CategoryResponse;
import com.cityevents.category.service.CategoryService;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.http.MediaType.APPLICATION_JSON;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@WebMvcTest(CategoryController.class)
public class CategoryControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CategoryService categoryService;

    @Nested
    @DisplayName("Create Category")
    class CreateCategoryTests {

        private static final String MUSIC = "Music";
        private static final String MUSIC_EVENTS = "Music events";
        private static final String DATE = "2026-01-01T10:00:00Z";

        @Test
        @WithMockUser(roles = "ADMIN")
        @DisplayName("Should create category successfully")
        void shouldCreateCategorySuccessfully() throws Exception {

            var request = new CreateCategoryRequest(
                    MUSIC,
                    MUSIC_EVENTS
            );

            var expectedResponse = new CategoryResponse(
                    1L,
                    MUSIC,
                    MUSIC_EVENTS,
                    true,
                    Instant.parse(DATE)
            );

            given(categoryService.createCategory(request))
                    .willReturn(expectedResponse);

            mockMvc.perform(post("/api/categories")
                            .with(csrf())
                            .contentType(APPLICATION_JSON)
                            .content("""
                                {
                                    "name": "Music",
                                    "description": "Music events"
                                }
                                """))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(1))
                    .andExpect(jsonPath("$.name").value(MUSIC))
                    .andExpect(jsonPath("$.description").value(MUSIC_EVENTS))
                    .andExpect(jsonPath("$.active").value(true))
                    .andExpect(jsonPath("$.createdAt")
                            .value(DATE));

            then(categoryService).should().createCategory(request);
        }
    }
}
