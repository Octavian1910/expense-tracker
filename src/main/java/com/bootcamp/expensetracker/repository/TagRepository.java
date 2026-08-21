package com.bootcamp.expensetracker.repository;

import com.bootcamp.expensetracker.model.Tag;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TagRepository extends JpaRepository<Tag, Long> {
}
