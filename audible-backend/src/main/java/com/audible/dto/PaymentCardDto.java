package com.audible.dto;

import java.time.LocalDate;

public class PaymentCardDto {
    private Long id;
    private String maskedPan;
    private String cardType;
    private LocalDate expiresOn;
    private String holderName;
    private String tokenizedNumber;
    private Integer cvv; // Only used when adding a new card, never stored or returned

    public PaymentCardDto() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMaskedPan() {
        return maskedPan;
    }

    public void setMaskedPan(String maskedPan) {
        this.maskedPan = maskedPan;
    }

    public String getCardType() {
        return cardType;
    }

    public void setCardType(String cardType) {
        this.cardType = cardType;
    }

    public LocalDate getExpiresOn() {
        return expiresOn;
    }

    public void setExpiresOn(LocalDate expiresOn) {
        this.expiresOn = expiresOn;
    }

    public String getHolderName() {
        return holderName;
    }

    public void setHolderName(String holderName) {
        this.holderName = holderName;
    }

    public String getTokenizedNumber() {
        return tokenizedNumber;
    }

    public void setTokenizedNumber(String tokenizedNumber) {
        this.tokenizedNumber = tokenizedNumber;
    }
    
    public Integer getCvv() {
        return cvv;
    }
    
    public void setCvv(Integer cvv) {
        this.cvv = cvv;
    }
}
