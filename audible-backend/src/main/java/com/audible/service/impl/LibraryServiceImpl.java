package com.audible.service.impl;

import com.audible.dto.AudiobookDto;
import com.audible.entity.Audiobook;
import com.audible.entity.Customer;
import com.audible.entity.LibraryEntry;
import com.audible.repository.AudiobookRepository;
import com.audible.repository.CustomerRepository;
import com.audible.repository.LibraryEntryRepository;
import com.audible.service.CartService;
import com.audible.service.LibraryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

import com.audible.exception.AudibleException;

@Service
@Transactional
public class LibraryServiceImpl implements LibraryService {

        @Autowired
        private LibraryEntryRepository libraryEntryRepository;
        @Autowired
        private CustomerRepository customerRepository;
        @Autowired
        private AudiobookRepository audiobookRepository;
        @Autowired
        private CartService cartService;

        @Override
        @Transactional(readOnly = true)
        public List<AudiobookDto> viewLibrary(Long customerId) throws AudibleException {
                Customer customer = customerRepository.findById(customerId)
                                .orElseThrow(() -> new AudibleException("error.customer.notfound"));
                return libraryEntryRepository.findByCustomer(customer)
                                .stream()
                                .map(entry -> mapAudiobookToDto(entry.getAudiobook()))
                                .collect(Collectors.toList());
        }

        @Override
        public void addToLibrary(Long customerId, Long audioId) throws AudibleException {
                Customer customer = customerRepository.findById(customerId)
                                .orElseThrow(() -> new AudibleException("error.customer.notfound"));
                Audiobook audiobook = audiobookRepository.findById(audioId)
                                .orElseThrow(() -> new AudibleException("error.audiobook.notfound"));

                boolean exists = libraryEntryRepository.findByCustomer(customer).stream()
                                .anyMatch(entry -> entry.getAudiobook().getId().equals(audioId));
                if (exists) {
                        throw new AudibleException("error.duplicate.audiobook.library");
                }

                LibraryEntry entry = new LibraryEntry();
                entry.setCustomer(customer);
                entry.setAudiobook(audiobook);
                libraryEntryRepository.save(entry);
        }

        @Override
        public void addCartItemsToLibrary(Long customerId) throws AudibleException {
                com.audible.dto.CartDto cart = cartService.viewCart(customerId);
                if (cart != null && cart.getItems() != null) {
                        for (com.audible.dto.CartItemDto item : cart.getItems()) {
                                try {
                                        addToLibrary(customerId, item.getAudiobook().getId());
                                } catch (AudibleException e) {
                                        // Ignore if already owned
                                }
                        }
                }
                cartService.clearCart(customerId);
        }

        @Override
        public void removeFromLibrary(Long customerId, Long audioId) throws AudibleException {
                Customer customer = customerRepository.findById(customerId)
                                .orElseThrow(() -> new AudibleException("error.customer.notfound"));
                libraryEntryRepository.findByCustomer(customer)
                                .stream()
                                .filter(entry -> entry.getAudiobook().getId().equals(audioId))
                                .findFirst()
                                .ifPresent(libraryEntryRepository::delete);
        }

        private AudiobookDto mapAudiobookToDto(Audiobook entity) {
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
