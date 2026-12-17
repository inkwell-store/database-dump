package com.wilson.inkwell.databasedump.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.wilson.inkwell.databasedump.entity.Author;

public interface AuthorRepository extends JpaRepository<Author, Integer> {
    
}
