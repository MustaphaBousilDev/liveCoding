package com.imedia.practice.dto.category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCategoryRequest(
    @NotBlank(message = "category of product must not be null")
    @Size(max = 100, min = 2, message = "name must be between 2 and 100 character")
    String name
) {
} 
