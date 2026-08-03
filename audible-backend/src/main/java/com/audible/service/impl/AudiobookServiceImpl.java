package com.audible.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.audible.dto.AudiobookDto;
import com.audible.exception.AudibleException;
import com.audible.entity.Audiobook;
import com.audible.repository.AudiobookRepository;
import com.audible.service.AudiobookService;

@Service
@Transactional(readOnly = true)
public class AudiobookServiceImpl implements AudiobookService {

    @Autowired
    private AudiobookRepository audiobookRepository;

    @Override
    public List<AudiobookDto> findAll() {
        List<AudiobookDto> books = new ArrayList<>();
        audiobookRepository.findAll().forEach(entity -> books.add(toDto(entity)));
        return books;
    }

    @Override
    public AudiobookDto findById(Long id) throws AudibleException {
        Audiobook audiobook = audiobookRepository.findById(id)
                .orElseThrow(() -> new AudibleException("error.audiobook.notfound"));
        return toDto(audiobook);
    }

    @Override
    public List<AudiobookDto> search(String query) {
        List<AudiobookDto> results = new ArrayList<>();
        audiobookRepository
                .findByTitleContainingIgnoreCaseOrAuthor_NameContainingIgnoreCaseOrNarratorContainingIgnoreCase(
                        query, query, query)
                .forEach(entity -> results.add(toDto(entity)));
        return results;
    }

    private AudiobookDto toDto(Audiobook entity) {
        AudiobookDto dto = new AudiobookDto();
        dto.setId(entity.getId());
        dto.setTitle(entity.getTitle());
        dto.setAuthor(entity.getAuthor() != null ? entity.getAuthor().getName() : null);
        dto.setNarrator(entity.getNarrator());
        dto.setDescription(entity.getDescription());
        dto.setPrice(entity.getPrice());
        dto.setRating(entity.getAverageRating());
        dto.setCoverImageUrl(entity.getCoverImageUrl());
        dto.setAudioUrl(entity.getAudioUrl());
        dto.setSampleUrl(entity.getSampleUrl());
        return dto;
    }
}
