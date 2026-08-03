package com.audible.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

import com.audible.entity.Audiobook;

public interface AudiobookRepository extends CrudRepository<Audiobook, Long> {

    List<Audiobook> findByTitleContainingIgnoreCaseOrAuthor_NameContainingIgnoreCaseOrNarratorContainingIgnoreCase(
            String title, String author, String narrator);
}

