package com.audible.service;

import com.audible.dto.CartDto;
import com.audible.exception.AudibleException;

public interface CartService {

    CartDto addToCart(Long customerId, Long audioId)throws AudibleException;

    CartDto removeFromCart(Long customerId, Long audioId)throws AudibleException;

    CartDto viewCart(Long customerId)throws AudibleException;

    void clearCart(Long customerId)throws AudibleException;
}

