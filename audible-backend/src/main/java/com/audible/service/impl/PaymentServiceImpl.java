package com.audible.service.impl;

import com.audible.dto.PaymentCardDto;
import com.audible.dto.PaymentRequestDto;
import com.audible.entity.Customer;
import com.audible.entity.PaymentCard;
import com.audible.entity.PaymentTransaction;
import com.audible.repository.CustomerRepository;
import com.audible.repository.PaymentCardRepository;
import com.audible.repository.PaymentTransactionRepository;
import com.audible.service.CartService;
import com.audible.service.LibraryService;
import com.audible.service.PaymentService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import com.audible.exception.AudibleException;

@Service
@Transactional
public class PaymentServiceImpl implements PaymentService {

    @Autowired
    private PaymentCardRepository paymentCardRepository;
    @Autowired
    private PaymentTransactionRepository paymentTransactionRepository;
    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private CartService cartService;
    @Autowired
    private LibraryService libraryService;

    @Override
    @Transactional(readOnly = true)
    public List<PaymentCardDto> listCards(Long customerId) throws AudibleException {
        Customer customer = findCustomer(customerId);
        return paymentCardRepository.findByCustomer(customer)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public PaymentCardDto addCard(PaymentCardDto request, Long customerId) throws AudibleException {
        // Validate CVV
        if (request.getCvv() == null) {
            throw new AudibleException("error.payment.cvv.required");
        }
        
        String cvvStr = String.valueOf(request.getCvv());
        if (cvvStr.length() < 3 || cvvStr.length() > 4) {
            throw new AudibleException("error.payment.cvv.invalid");
        }
        
        Customer customer = findCustomer(customerId);
        PaymentCard card = new PaymentCard();
        card.setCustomer(customer);
        card.setMaskedPan(request.getMaskedPan());
        card.setHolderName(request.getHolderName());
        card.setCardType(request.getCardType());
        card.setExpiresOn(request.getExpiresOn() != null ? request.getExpiresOn() : LocalDate.now());
        card.setTokenizedNumber("tok_" + UUID.randomUUID().toString().substring(0, 12));
        
        // Hash and store the CVV
        card.setCvvHash(passwordEncoder.encode(cvvStr));
        
        PaymentCard saved = paymentCardRepository.save(card);
        return toDto(saved);
    }

    @Override
    public Long makePayment(PaymentRequestDto request) throws AudibleException {
        Customer customer = findCustomer(request.getCustomerId());

        // Validate CVV
        if (request.getCvv() == null) {
            throw new AudibleException("error.payment.cvv.required");
        }

        String cvvStr = String.valueOf(request.getCvv());
        if (cvvStr.length() < 3 || cvvStr.length() > 4) {
            throw new AudibleException("error.payment.cvv.invalid");
        }

        // Validate card token exists and belongs to customer
        if (request.getCardToken() == null || request.getCardToken().trim().isEmpty()) {
            throw new AudibleException("error.payment.card.required");
        }

        PaymentCard card = paymentCardRepository.findByCustomer(customer)
                .stream()
                .filter(c -> c.getTokenizedNumber().equals(request.getCardToken()))
                .findFirst()
                .orElseThrow(() -> new AudibleException("error.payment.card.notfound"));

        // Validate card is not expired
        if (card.getExpiresOn().isBefore(LocalDate.now())) {
            throw new AudibleException("error.payment.card.expired");
        }

        // Verify CVV against the stored hash
        if (!passwordEncoder.matches(String.valueOf(request.getCvv()), card.getCvvHash())) {
            throw new AudibleException("error.payment.cvv.mismatch");
        }

        PaymentTransaction transaction = new PaymentTransaction();
        transaction.setCustomer(customer);
        transaction.setAmount(request.getAmount());
        transaction.setDiscountApplied(calculateDiscountedPrice(customer.getId(), request.getAmount()));
        transaction.setStatus("SUCCESS");
        PaymentTransaction saved = paymentTransactionRepository.save(transaction);

        libraryService.addCartItemsToLibrary(customer.getId());
        cartService.clearCart(customer.getId());
        return saved.getId();
    }

    @Override
    public BigDecimal calculateDiscountedPrice(Long customerId, BigDecimal amount) {
        // Placeholder discount logic: 5% off for demonstration.
        return amount.multiply(BigDecimal.valueOf(0.05));
    }

    private Customer findCustomer(Long customerId) throws AudibleException {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new AudibleException("error.customer.notfound"));
    }

    private PaymentCardDto toDto(PaymentCard entity) {
        PaymentCardDto dto = new PaymentCardDto();
        dto.setId(entity.getId());
        dto.setMaskedPan(entity.getMaskedPan());
        dto.setCardType(entity.getCardType());
        dto.setExpiresOn(entity.getExpiresOn());
        dto.setHolderName(entity.getHolderName());
        dto.setTokenizedNumber(entity.getTokenizedNumber());
        return dto;
    }
}
