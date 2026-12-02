package com.cityevents.category.service;

import com.cityevents.category.dto.request.CreateCategoryRequest;
import com.cityevents.category.dto.request.UpdateCategoryRequest;
import com.cityevents.category.dto.response.CategoryResponse;
import com.cityevents.category.entity.Category;

import java.util.List;

public interface CategoryService {
    CategoryResponse createCategory(CreateCategoryRequest request);

    CategoryResponse updateCategory(Long id, UpdateCategoryRequest request);

    CategoryResponse getCategoryById(Long id);

    List<CategoryResponse> getAllActiveCategories();

    void activateCategory(Long id);

    void deactivateCategory(Long id);
}
