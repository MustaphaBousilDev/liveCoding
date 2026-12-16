package com.imedia.practice.dto.product;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record UpdateProductRequest(
    @Size(min = 2,max = 200 , message = "name must be between 2 and 200 character")
    String name,
    @Size(min = 2, max = 200, message = "description must be between 2 and 200 character")
    String description, 
    @PositiveOrZero(message = "stock must be positive or zero")
    Integer stock,
    @Positive(message = "price cents must be positive number")
    Integer priceCent
) {
    
} 
