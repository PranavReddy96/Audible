package com.audible.controller;

import com.audible.dto.AudiobookDto;
import com.audible.exception.AudibleException;
import com.audible.service.LibraryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@RestController
@RequestMapping("/library")
public class LibraryController {

    @Autowired
    private LibraryService libraryService;

    @GetMapping("/{customerId}")
    public ResponseEntity<List<AudiobookDto>> viewLibrary(@PathVariable Long customerId) throws AudibleException {
        return ResponseEntity.ok(libraryService.viewLibrary(customerId));
    }

    @PostMapping("/add/{customerId}/{audioId}")
    public ResponseEntity<Void> addToLibrary(@PathVariable Long customerId, @PathVariable Long audioId) throws AudibleException {
        libraryService.addToLibrary(customerId, audioId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/add-cart/{customerId}")
    public ResponseEntity<Void> addCartToLibrary(@PathVariable Long customerId) throws AudibleException {
        libraryService.addCartItemsToLibrary(customerId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/delete/{customerId}/{audioId}")
    public ResponseEntity<Void> remove(@PathVariable Long customerId, @PathVariable Long audioId) throws AudibleException {
        libraryService.removeFromLibrary(customerId, audioId);
        return ResponseEntity.noContent().build();
    }
}

