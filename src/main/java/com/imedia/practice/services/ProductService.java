package com.imedia.practice.services;

import java.util.List;
import java.util.Optional;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.imedia.practice.dto.product.CreateProductRequest;
import com.imedia.practice.dto.product.ProductResponse;
import com.imedia.practice.dto.product.UpdateProductRequest;
import com.imedia.practice.entities.*;
import com.imedia.practice.exceptions.ResourceAlreadyExistException;
import com.imedia.practice.exceptions.ResourceNotFoundException;
import com.imedia.practice.repositories.CategoryRepository;
import com.imedia.practice.repositories.ProductRepository;


import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public List<ProductResponse> getAllProduct(){
        return productRepository.findAll().stream()
        .map(ProductResponse::from)
        .toList();

    }

    public ProductResponse getProduct(Long id) {
        Optional<Product>  product = productRepository.findById(id);
        if(!product.isPresent()){
           throw new ResourceNotFoundException("Product not found");
        }
        return  ProductResponse.from(product.get());
    }

    public ProductResponse createProduct(CreateProductRequest productDto) {

        Optional<Product> prOptional= productRepository.findByName(productDto.name());
        if(prOptional.isPresent()){
           throw new ResourceAlreadyExistException("Product with name: " + productDto.name()+ " Already Exist in DB"); 
        }

        Category category = categoryRepository.findById(productDto.categoryId())
        .orElseThrow(()-> new ResourceNotFoundException("Category with id: " + productDto.categoryId() + " Not Found"))
        ;
        
        
        Product product = Product.builder()
           .name(productDto.name())
           .description(productDto.description())
           .stock(productDto.stock())
           .category(category)
           .priceCent(productDto.priceCent())
        .build();
        
        Product saved =  productRepository.save(product);
        return ProductResponse.from(saved);
    }


    @Transactional
    public ProductResponse updatePorudct(Long id,UpdateProductRequest product) {
        Product existProduct = productRepository.findById(id)
        .orElseThrow(()-> new ResourceNotFoundException("Product Not Found"));
        existProduct.setDescription(product.description()!= null ? product.description() : existProduct.getDescription());
        existProduct.setName(product.name()!= null ? product.name() : existProduct.getName());
        existProduct.setPriceCent(product.priceCent()!= null  ? product.priceCent() : existProduct.getPriceCent());
        existProduct.setStock(product.stock() != null ? product.stock() : existProduct.getStock());
        
        return ProductResponse.from(existProduct);
    }


    @Transactional
    public void deleteProduct(Long id) {
        Product existProduct = productRepository.findById(id)
        .orElseThrow(()-> new ResourceNotFoundException("Product Not Found"));
        productRepository.delete(existProduct);
    }
}
