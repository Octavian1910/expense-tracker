package com.bootcamp.expensetracker.service;

import com.bootcamp.expensetracker.model.Category;
import com.bootcamp.expensetracker.model.Tag;

import java.util.List;

public interface CategoryService {

    List<Category> findAll();

    Category save(Category category);

    Category findById(Long id);

    void deleteById(Long id);

}
