package com.cityevents.categories.service;

import com.cityevents.category.dto.request.CreateCategoryRequest;
import com.cityevents.category.dto.request.UpdateCategoryRequest;
import com.cityevents.category.dto.response.CategoryResponse;
import com.cityevents.category.entity.Category;
import com.cityevents.category.exception.CategoryAlreadyExistsException;
import com.cityevents.category.exception.CategoryNotFoundException;
import com.cityevents.category.mapper.CategoryMapper;
import com.cityevents.category.repository.CategoryRepository;
import com.cityevents.category.service.CategoryServiceImpl;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {
    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private CategoryMapper categoryMapper;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    private CreateCategoryRequest request;
    private UpdateCategoryRequest requestUpdate;
    private Category category;


    private static final String MUSIC = "Music";
    private  static final String PAINTING = "Painting";
    private  static final String MUSIC_EVENTS = "Music events";
    private  static final String PAINTING_EVENTS = "Painting events";
    private  static final String PLAYING_MUSIC = "Playing music";
    private  static final String DATE = "2026-01-01T10:00:00Z";
    private static final Long categoryId = 1L;

    @BeforeEach
    void setUp() {
        request = new CreateCategoryRequest(MUSIC, MUSIC_EVENTS);
        requestUpdate = new UpdateCategoryRequest(MUSIC, PLAYING_MUSIC);
        category = new Category(MUSIC, MUSIC_EVENTS);
    }

    @Nested
    @DisplayName("Create Category")
    class CreateCategoryTests {

        @Test
        @DisplayName("Should create category successfully")
        void shouldCreateCategorySuccessfully() {

            var expectedResponse = new CategoryResponse(
                    categoryId,
                    MUSIC,
                    MUSIC_EVENTS,
                    true,
                    Instant.parse(DATE)
            );

            given(categoryRepository.existsByNameIgnoreCase(MUSIC)).willReturn(false);

            given(categoryMapper.toCategory(request)).willReturn(category);

            given(categoryRepository.save(category)).willReturn(category);

            given(categoryMapper.toResponse(category)).willReturn(expectedResponse);

            var actualResponse = categoryService.createCategory(request);

            assertThat(actualResponse).isEqualTo(expectedResponse);

            then(categoryRepository).should().existsByNameIgnoreCase(MUSIC);

            then(categoryRepository).should().save(category);
        }

        @Test
        @DisplayName("Should throw exception when category already exists")
        void shouldThrowExceptionWhenCategoryAlreadyExists() {
            given(categoryRepository.existsByNameIgnoreCase(MUSIC)).willReturn(true);

            assertThatThrownBy(() -> categoryService.createCategory(request)).isInstanceOf(CategoryAlreadyExistsException.class);

            then(categoryRepository).should().existsByNameIgnoreCase(MUSIC);
            then(categoryRepository).should(never()).save(any(Category.class));

            verifyNoInteractions(categoryMapper);
        }
    }

    @Nested
    @DisplayName("Update Category")
    class UpdateCategoryTests {
        @Test
        @DisplayName("Should update category successfully")
        void shouldUpdateCategorySuccessfully() {
            var expectedResponse = new CategoryResponse(categoryId, MUSIC, PLAYING_MUSIC, true, Instant.parse(DATE));

            given(categoryRepository.findById(categoryId)).willReturn(Optional.of(category));

            given(categoryRepository.existsByNameIgnoreCaseAndIdNot(MUSIC, categoryId)).willReturn(false);

            given(categoryMapper.toResponse(category)).willReturn(expectedResponse);

            var actualResponse = categoryService.updateCategory(categoryId, requestUpdate);

            assertThat(actualResponse).isEqualTo(expectedResponse);

            then(categoryRepository).should().findById(categoryId);

            then(categoryRepository).should().existsByNameIgnoreCaseAndIdNot(MUSIC, categoryId);

            then(categoryMapper).should().toResponse(category);
        }

        @Test
        @DisplayName("Should update only description when name is not provided")
        void shouldUpdateOnlyDescriptionWhenNameIsNotProvided() {
            var request = new UpdateCategoryRequest(null, PLAYING_MUSIC);

            var expectedResponse = new CategoryResponse(categoryId, MUSIC, PLAYING_MUSIC, true, Instant.parse(DATE));

            given(categoryRepository.findById(categoryId)).willReturn(Optional.of(category));

            given(categoryMapper.toResponse(category)).willReturn(expectedResponse);

            var actualResponse = categoryService.updateCategory(categoryId, request);

            assertThat(actualResponse).isEqualTo(expectedResponse);
            assertThat(category.getName()).isEqualTo(MUSIC);
            assertThat(category.getDescription()).isEqualTo(PLAYING_MUSIC);

            then(categoryRepository).should(never()).existsByNameIgnoreCaseAndIdNot(anyString(), anyLong());

            then(categoryMapper).should().toResponse(category);
        }

        @Test
        @DisplayName("Should throw exception when category with the same name already exists")
        void shouldThrowExceptionWhenCategoryWithTheSameNameAlreadyExists() {

            var request = new UpdateCategoryRequest(PAINTING, "Painting for adults");

            given(categoryRepository.findById(categoryId)).willReturn(Optional.of(new Category(MUSIC, MUSIC_EVENTS)));

            given(categoryRepository.existsByNameIgnoreCaseAndIdNot(PAINTING, categoryId)).willReturn(true);

            assertThatThrownBy(() -> categoryService.updateCategory(categoryId, request)).isInstanceOf(CategoryAlreadyExistsException.class);

            then(categoryRepository).should().existsByNameIgnoreCaseAndIdNot(PAINTING, categoryId);

            verifyNoInteractions(categoryMapper);
        }
    }

    @Nested
    @DisplayName("Get Category")
    class GetCategoryTests {
        @Test
        @DisplayName("Should return category when it exists")
        void shouldReturnCategoryWhenItExists() {

            var expectedResponse = new CategoryResponse(categoryId, MUSIC, MUSIC_EVENTS, true, Instant.parse(DATE));

            given(categoryRepository.findById(categoryId)).willReturn(Optional.of(category));

            given(categoryMapper.toResponse(category)).willReturn(expectedResponse);

            var actualResponse = categoryService.getCategoryById(categoryId);

            assertThat(actualResponse).isEqualTo(expectedResponse);

            then(categoryRepository).should().findById(categoryId);

            then(categoryMapper).should().toResponse(category);
        }

        @Test
        @DisplayName("Should throw exception when category does not exist")
        void shouldThrowExceptionWhenCategoryDoesNotExist() {
            given(categoryRepository.findById(categoryId)).willReturn(Optional.empty());

            assertThatThrownBy(() -> categoryService.getCategoryById(categoryId)).isInstanceOf(CategoryNotFoundException.class);

            then(categoryRepository).should().findById(categoryId);

            verifyNoInteractions(categoryMapper);
        }
    }

    @Nested
    @DisplayName("Get All Active Categories")
    class GetAllActiveCategoriesTests {

        @Test
        @DisplayName("Should return all active categories")
        void shouldReturnAllActiveCategories() {
            var musicCategory = category;
            var paintingCategory = new Category(PAINTING, PAINTING_EVENTS);

            var categories = List.of(musicCategory, paintingCategory);

            var musicResponse = new CategoryResponse(categoryId, MUSIC, MUSIC_EVENTS, true, Instant.parse(DATE));

            var paintingResponse = new CategoryResponse(2L, PAINTING, PAINTING_EVENTS, true, Instant.parse(DATE));

            given(categoryRepository.findAllByActiveTrue()).willReturn(categories);
            given(categoryMapper.toResponse(musicCategory)).willReturn(musicResponse);
            given(categoryMapper.toResponse(paintingCategory)).willReturn(paintingResponse);

            var actualResponses = categoryService.getAllActiveCategories();

            assertThat(actualResponses).containsExactly(musicResponse, paintingResponse);

            then(categoryRepository).should().findAllByActiveTrue();
            then(categoryMapper).should().toResponse(musicCategory);
            then(categoryMapper).should().toResponse(paintingCategory);
        }

    }

    @Nested
    @DisplayName("Activate Category")
    class ActivateCategoryTests {
        @Test
        @DisplayName("Should activate category successfully")
        void shouldActivateCategorySuccessfully() {
            category.deactivate();

            given(categoryRepository.findById(categoryId)).willReturn(Optional.of(category));

            categoryService.activateCategory(categoryId);

            assertThat(category.isActive()).isTrue();

            then(categoryRepository).should().findById(categoryId);
        }
    }

    @Nested
    @DisplayName("Deactivate Category")
    class DeactivateCategoryTests {

        @Test
        @DisplayName("Should deactivate category successfully")
        void shouldDeactivateCategorySuccessfully() {

            given(categoryRepository.findById(categoryId)).willReturn(Optional.of(category));

            categoryService.deactivateCategory(categoryId);

            assertThat(category.isActive()).isFalse();

            then(categoryRepository).should().findById(categoryId);
        }
    }
}
