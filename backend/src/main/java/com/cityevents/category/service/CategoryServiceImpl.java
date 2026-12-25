package com.cityevents.category.service;

import com.cityevents.category.dto.request.CreateCategoryRequest;
import com.cityevents.category.dto.request.UpdateCategoryRequest;
import com.cityevents.category.dto.response.CategoryResponse;
import com.cityevents.category.entity.Category;
import com.cityevents.category.exception.CategoryAlreadyExistsException;
import com.cityevents.category.exception.CategoryNotFoundException;
import com.cityevents.category.exception.InvalidCategoryNameException;
import com.cityevents.category.mapper.CategoryMapper;
import com.cityevents.category.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Transactional(readOnly = true)
@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;


    public CategoryServiceImpl(CategoryRepository categoryRepository, CategoryMapper categoryMapper) {
        this.categoryRepository = categoryRepository;
        this.categoryMapper = categoryMapper;
    }

    @Transactional
    @Override
    public CategoryResponse createCategory(CreateCategoryRequest request) {
        String normalizedName = request.name().trim();

        if(categoryRepository.existsByNameIgnoreCase(normalizedName)) {
            throw new CategoryAlreadyExistsException(normalizedName);
        }
        var category = categoryMapper.toCategory(request);
        return categoryMapper.toResponse(categoryRepository.save(category));
    }

    @Transactional
    @Override
    public CategoryResponse updateCategory(Long id, UpdateCategoryRequest request) {
        var category = getCategoryOrThrow(id);

        if (request.name() != null) {
            String normalizedName = request.name().trim();

            if (normalizedName.isBlank()) {
                throw new InvalidCategoryNameException();
            }

            if (categoryRepository.existsByNameIgnoreCaseAndIdNot(normalizedName, id)) {
                throw new CategoryAlreadyExistsException(normalizedName);
            }

            category.rename(normalizedName);
        }

        category.updateDescription(request.description());

        return categoryMapper.toResponse(category);
    }

    @Override
    public CategoryResponse getCategoryById(Long id) {
        var category = getCategoryOrThrow(id);

        return categoryMapper.toResponse(category);
    }

    @Override
    public List<CategoryResponse> getAllActiveCategories() {
        return categoryRepository.findAllByActiveTrue().stream().map(categoryMapper::toResponse).toList();
    }

    @Transactional
    @Override
    public void activateCategory(Long id) {
        var category = getCategoryOrThrow(id);

        category.activate();
    }

    @Transactional
    @Override
    public void deactivateCategory(Long id) {
        var category = getCategoryOrThrow(id);

        category.deactivate();
    }

    private Category getCategoryOrThrow(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));
    }
}