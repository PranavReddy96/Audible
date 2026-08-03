package com.audible.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.audible.entity.Author;

public interface AuthorRepository extends JpaRepository<Author, Long> {
}

