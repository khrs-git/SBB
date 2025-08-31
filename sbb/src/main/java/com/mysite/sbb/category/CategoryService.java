package com.mysite.sbb.category;

import com.mysite.sbb.DataNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@RequiredArgsConstructor
@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public Category create(String name){
        Optional<Category> existingCategory = this.categoryRepository.findByName(name);
        if(existingCategory.isPresent()){
            throw new IllegalArgumentException("이미 존재하는 카테고리입니다.");
        }
        Category category = new Category();
        category.setName(name);
        return this.categoryRepository.save(category);
    }

    public Category getCategoryByName(String name){
        Optional<Category> oc = this.categoryRepository.findByName(name);
        if(oc.isPresent()){
            return oc.get();
        }else{
            throw new DataNotFoundException("category not found");
        }
    }
}
