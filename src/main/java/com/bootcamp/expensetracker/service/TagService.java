package com.bootcamp.expensetracker.service;

import com.bootcamp.expensetracker.model.Tag;

import java.util.List;

public interface TagService {

    List<Tag> findAll();

    Tag save(Tag tag);

    Tag findById(Long id);

    void deleteById(Long id);

}
