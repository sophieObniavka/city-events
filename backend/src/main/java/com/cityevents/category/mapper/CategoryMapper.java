package com.cityevents.category.mapper;

import com.cityevents.category.dto.request.CreateCategoryRequest;
import com.cityevents.category.dto.request.UpdateCategoryRequest;
import com.cityevents.category.dto.response.CategoryResponse;
import com.cityevents.category.entity.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    public CategoryResponse toResponse(Category category);

    public Category toCategory(CategoryResponse response);

    @Mapping(target = "name", qualifiedByName = "trimName")
    public Category toCategory(CreateCategoryRequest request);

    @Mapping(target = "name", qualifiedByName = "trimName")
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    void updateCategory(UpdateCategoryRequest request, @MappingTarget Category category);

    @Named("trimName")
    default String trimName(String name) {
        return name == null ? null : name.trim();
    }
}
