package com.audible.controller;

import com.audible.dto.AudiobookDto;
import com.audible.exception.AudibleException;
import com.audible.service.AudiobookService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@RestController
@RequestMapping("/audiobook")
public class AudiobookController {

    @Autowired
    private AudiobookService audiobookService;

    @GetMapping("/all-audiobooks")
    public ResponseEntity<List<AudiobookDto>> findAll() throws AudibleException {
        return ResponseEntity.ok(audiobookService.findAll());
    }

    @GetMapping("/view-audio/{audioId}")
    public ResponseEntity<AudiobookDto> findById(@PathVariable Long audioId) throws AudibleException {
        return ResponseEntity.ok(audiobookService.findById(audioId));
    }

    @GetMapping("/search")
    public ResponseEntity<List<AudiobookDto>> search(@RequestParam @NotBlank String query) throws AudibleException {
        return ResponseEntity.ok(audiobookService.search(query));
    }
}

