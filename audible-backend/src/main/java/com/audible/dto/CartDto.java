package com.audible.dto;

import java.util.ArrayList;
import java.util.List;

public class CartDto {
    private Long cartId;
    private List<CartItemDto> items = new ArrayList<>();
    private Double total;

    public CartDto() {
    }

    public Long getCartId() {
        return cartId;
    }

    public void setCartId(Long cartId) {
        this.cartId = cartId;
    }

    public List<CartItemDto> getItems() {
        return items;
    }

    public void setItems(List<CartItemDto> items) {
        this.items = items;
    }

    public Double getTotal() {
        return total;
    }

    public void setTotal(Double total) {
        this.total = total;
    }
}

