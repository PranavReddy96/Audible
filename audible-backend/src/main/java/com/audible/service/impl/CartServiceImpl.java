package com.audible.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.audible.dto.CartDto;
import com.audible.dto.CartItemDto;
import com.audible.entity.Audiobook;
import com.audible.entity.Cart;
import com.audible.entity.CartItem;
import com.audible.entity.Customer;
import com.audible.repository.AudiobookRepository;
import com.audible.repository.CartRepository;
import com.audible.repository.CustomerRepository;
import com.audible.service.CartService;

import com.audible.exception.AudibleException;

@Service
@Transactional
public class CartServiceImpl implements CartService {

    @Autowired
    private CartRepository cartRepository;
    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private AudiobookRepository audiobookRepository;

    @Override
    public CartDto addToCart(Long customerId, Long audioId) throws AudibleException {
        Cart cart = resolveCart(customerId);
        boolean exists = cart.getItems().stream()
                .anyMatch(item -> item.getAudiobook().getId().equals(audioId));
        if (exists) {
            throw new AudibleException("error.duplicate.audiobook.cart");
        }

        Audiobook audiobook = audiobookRepository.findById(audioId)
                .orElseThrow(() -> new AudibleException("error.audiobook.notfound"));
        CartItem item = new CartItem();
        item.setCart(cart);
        item.setAudiobook(audiobook);
        item.setPriceSnapshot(audiobook.getPrice());
        cart.getItems().add(item);
        Cart saved = cartRepository.save(cart);
        return mapToDto(saved);
    }

    @Override
    public CartDto removeFromCart(Long customerId, Long audioId) throws AudibleException {
        Cart cart = resolveCart(customerId);
        cart.getItems().removeIf(item -> item.getAudiobook().getId().equals(audioId));
        Cart saved = cartRepository.save(cart);
        return mapToDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public CartDto viewCart(Long customerId) throws AudibleException {
        Cart cart = resolveCart(customerId);
        return mapToDto(cart);
    }

    @Override
    public void clearCart(Long customerId) throws AudibleException {
        Cart cart = resolveCart(customerId);
        cart.getItems().clear();
        cartRepository.save(cart);
    }

    private Cart resolveCart(Long customerId) throws AudibleException {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new AudibleException("error.customer.notfound"));
        return cartRepository.findByCustomer(customer)
                .orElseGet(() -> {
                    Cart cart = new Cart();
                    cart.setCustomer(customer);
                    return cartRepository.save(cart);
                });
    }

    private CartDto mapToDto(Cart cart) {
        CartDto dto = new CartDto();
        dto.setCartId(cart.getId());

        List<CartItemDto> itemDtos = cart.getItems().stream()
                .map(this::mapItemToDto)
                .collect(java.util.stream.Collectors.toList());
        dto.setItems(itemDtos);

        double total = cart.getItems().stream()
                .map(CartItem::getPriceSnapshot)
                .filter(value -> value != null)
                .mapToDouble(Double::doubleValue)
                .sum();
        dto.setTotal(total);
        return dto;
    }

    private CartItemDto mapItemToDto(CartItem item) {
        CartItemDto dto = new CartItemDto();
        dto.setId(item.getId());
        dto.setPriceSnapshot(item.getPriceSnapshot());
        dto.setAudiobook(mapAudiobookToDto(item.getAudiobook()));
        return dto;
    }

    private com.audible.dto.AudiobookDto mapAudiobookToDto(Audiobook entity) {
        com.audible.dto.AudiobookDto dto = new com.audible.dto.AudiobookDto();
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
