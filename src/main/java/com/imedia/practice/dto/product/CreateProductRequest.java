package com.imedia.practice.dto.product;


import jakarta.validation.constraints.NotBlank;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;


public record CreateProductRequest(
    @NotBlank(message = "name must not be blank")
    @Size(min = 2,max = 200, message = "Name must be between 2 and 200 character")
    String name,

    @Positive
    Long categoryId,

    @Size(min = 2, max = 200, message = "Description must between 2 and 200")
    String description,

    @PositiveOrZero(message = "sotck must be bigger than 0")
    @NotNull
    int stock,
    
    @NotNull
    @Positive(message = "priceCents must be positive or 0")
    int priceCent
) {
}
