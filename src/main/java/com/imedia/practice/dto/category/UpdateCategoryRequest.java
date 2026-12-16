package com.imedia.practice.dto.category;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateCategoryRequest(
    @Size(min = 2, max = 100, message = "update name require character between 2 and 100")
    @NotBlank(message = "update name require no blank")
    String name
) {
} 
