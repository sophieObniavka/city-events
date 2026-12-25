package com.cityevents.category.exception;

public class InvalidCategoryNameException extends RuntimeException {
    public InvalidCategoryNameException() {
        super("Category name cannot be empty");
    }
}
