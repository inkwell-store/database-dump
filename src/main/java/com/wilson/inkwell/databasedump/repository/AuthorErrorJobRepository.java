package com.wilson.inkwell.databasedump.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.wilson.inkwell.databasedump.entity.AuthorErrorJob;

public interface AuthorErrorJobRepository extends JpaRepository<AuthorErrorJob, Integer> {
    
}
