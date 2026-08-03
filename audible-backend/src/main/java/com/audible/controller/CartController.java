package com.audible.controller;

import com.audible.dto.CartDto;
import com.audible.exception.AudibleException;
import com.audible.service.CartService;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Autowired;

@RestController
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @PostMapping("/addtocart/{customerId}/{audioId}")
    public ResponseEntity<CartDto> addToCart(@PathVariable Long customerId, @PathVariable Long audioId) throws AudibleException {
        return ResponseEntity.ok(cartService.addToCart(customerId, audioId));
    }

    @GetMapping("/viewcart/{customerId}")
    public ResponseEntity<CartDto> viewCart(@PathVariable Long customerId) throws AudibleException {
        return ResponseEntity.ok(cartService.viewCart(customerId));
    }

    @DeleteMapping("/delete/{customerId}/{audioId}")
    public ResponseEntity<CartDto> deleteItem(@PathVariable Long customerId, @PathVariable Long audioId) throws AudibleException {
        return ResponseEntity.ok(cartService.removeFromCart(customerId, audioId));
    }

    @DeleteMapping("/clear/{customerId}")
    public ResponseEntity<Void> clear(@PathVariable @NotNull Long customerId) throws AudibleException {
        cartService.clearCart(customerId);
        return ResponseEntity.noContent().build();
    }
}

