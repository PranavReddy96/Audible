package com.audible.service;

import java.math.BigDecimal;
import java.util.List;

import com.audible.dto.PaymentCardDto;
import com.audible.dto.PaymentRequestDto;
import com.audible.exception.AudibleException;

public interface PaymentService {

    List<PaymentCardDto> listCards(Long customerId)throws AudibleException;

    PaymentCardDto addCard(PaymentCardDto request, Long customerId)throws AudibleException;

    Long makePayment(PaymentRequestDto request)throws AudibleException;

    BigDecimal calculateDiscountedPrice(Long customerId, BigDecimal amount)throws AudibleException;
}

