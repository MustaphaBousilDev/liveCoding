package com.imedia.practice.dto.category;


import com.imedia.practice.entities.Category;

import lombok.Builder;

@Builder
public record CategoryResponse(
    Long id,
    String name
) {
    public static CategoryResponse from(Category category) {
        return CategoryResponse.builder()
        .name(category.getName())
        .id(category.getId())
        .build();
    }
}
