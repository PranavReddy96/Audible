package com.audible.dto;

public class CartItemDto {
    private Long id;
    private AudiobookDto audiobook;
    private Double priceSnapshot;

    public CartItemDto() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public AudiobookDto getAudiobook() {
        return audiobook;
    }

    public void setAudiobook(AudiobookDto audiobook) {
        this.audiobook = audiobook;
    }

    public Double getPriceSnapshot() {
        return priceSnapshot;
    }

    public void setPriceSnapshot(Double priceSnapshot) {
        this.priceSnapshot = priceSnapshot;
    }
}

