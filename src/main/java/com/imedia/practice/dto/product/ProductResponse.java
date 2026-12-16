package com.imedia.practice.dto.product;
import com.imedia.practice.entities.Product;
import lombok.Builder;

@Builder
public record ProductResponse(
    Long id,
    String name,
    String description,
    int stock,
    int priceCents 
) {
    public static ProductResponse from(Product product) {
        return ProductResponse.builder()
        .id(product.getId())
        .name(product.getName())
        .description(product.getDescription())
        .stock(product.getStock())
        .priceCents(product.getPriceCent())
        .build();
    }
}
