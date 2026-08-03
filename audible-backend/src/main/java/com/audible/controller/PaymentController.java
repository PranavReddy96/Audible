package com.audible.controller;

import com.audible.dto.AudiobookDto;
import com.audible.dto.PaymentCardDto;
import com.audible.dto.PaymentRequestDto;
import com.audible.exception.AudibleException;
import com.audible.service.LibraryService;
import com.audible.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/payment")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;
    @Autowired
    private LibraryService libraryService;

    @PostMapping("/pay/{customerId}/{amount}")
    public ResponseEntity<Long> pay(@PathVariable Long customerId, @PathVariable BigDecimal amount,
                                    @Valid @RequestBody PaymentRequestDto requestDto) throws AudibleException {
        requestDto.setCustomerId(customerId);
        requestDto.setAmount(amount);
        return ResponseEntity.ok(paymentService.makePayment(requestDto));
    }

    @GetMapping("/viewcards/{customerId}")
    public ResponseEntity<List<PaymentCardDto>> viewCards(@PathVariable Long customerId) throws AudibleException {
        return ResponseEntity.ok(paymentService.listCards(customerId));
    }

    @PostMapping("/addcard/{customerId}")
    public ResponseEntity<PaymentCardDto> addCard(@PathVariable Long customerId,
                                                  @Valid @RequestBody PaymentCardDto request) throws AudibleException {
        return ResponseEntity.ok(paymentService.addCard(request, customerId));
    }

    @GetMapping("/ordered-audiobooks/{customerId}")
    public ResponseEntity<List<AudiobookDto>> orderedAudiobooks(@PathVariable Long customerId) throws AudibleException {
        return ResponseEntity.ok(libraryService.viewLibrary(customerId));
    }

    @PostMapping("/discounted-price/{customerId}")
    public ResponseEntity<BigDecimal> discountedPrice(@PathVariable Long customerId,
                                                      @RequestBody PaymentRequestDto requestDto) throws AudibleException {
        requestDto.setCustomerId(customerId);
        return ResponseEntity.ok(paymentService.calculateDiscountedPrice(customerId, requestDto.getAmount()));
    }
}

