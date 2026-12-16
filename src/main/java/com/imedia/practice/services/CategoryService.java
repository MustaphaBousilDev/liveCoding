package com.imedia.practice.services;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.imedia.practice.dto.category.CategoryResponse;
import com.imedia.practice.dto.category.CreateCategoryRequest;
import com.imedia.practice.dto.category.UpdateCategoryRequest;
import com.imedia.practice.entities.Category;
import com.imedia.practice.exceptions.ResourceAlreadyExistException;
import com.imedia.practice.exceptions.ResourceNotFoundException;
import com.imedia.practice.repositories.CategoryRepository;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class CategoryService {
    
    private final CategoryRepository categoryRepository;


    public List<CategoryResponse> getAllCategory(){
       return categoryRepository.findAll().stream()
       .map(CategoryResponse::from).toList();
    }

    public CategoryResponse getCategory(Long id){
        Category category = categoryRepository.findById(id).orElseThrow(
            ()-> new ResourceNotFoundException("Category Not Found")
        );
        return CategoryResponse.from(category);
    }

    public CategoryResponse createCategory(CreateCategoryRequest categoryRequest) {
        Optional<Category> cOptional = categoryRepository.findByName(categoryRequest.name());
        if(cOptional.isPresent()){
          throw new ResourceAlreadyExistException("Category Already exists with name: "+categoryRequest.name());
        }
        Category category = Category.builder()
        .name(categoryRequest.name())
        .build();

        Category saved = categoryRepository.save(category);
        return CategoryResponse.from(saved);
    }

    public CategoryResponse updateCategory(Long id, UpdateCategoryRequest updateCategoryRequest){
        Category category = categoryRepository.findById(id)
        .orElseThrow(
            ()-> new ResourceNotFoundException("Category with id: "+ id + " Not Found")
        );
        category.setName(updateCategoryRequest.name());

        return CategoryResponse.from(category);
    }


    @Transactional
    public CategoryResponse updateCategory(UpdateCategoryRequest uRequest, Long id){
       Category category = categoryRepository.findById(id).orElseThrow(
        ()-> new ResourceNotFoundException("Category with id: "+ id+ " Not Found")
       );
       category.setName(uRequest.name() != null ? uRequest.name() : category.getName());

       return CategoryResponse.from(category);


    }

}
