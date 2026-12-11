package com.example.orderservice.service;

import com.example.orderservice.entity.Cart;
import com.example.orderservice.entity.CartItem;
import com.example.orderservice.exception.ResourceNotFoundException;
import com.example.orderservice.repository.CartItemRepository;
import com.example.orderservice.repository.CartRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
public class CartItemService {

    private final CartItemRepository cartItemRepository;
    private final CartRepository cartRepository;

    public CartItemService(CartItemRepository cartItemRepository, CartRepository cartRepository) {
        this.cartItemRepository = cartItemRepository;
        this.cartRepository = cartRepository;
    }

    public List<CartItem> getAll(Long cartId) {
        if (cartId != null) {
            return cartItemRepository.findByCart_Id(cartId);
        }
        return cartItemRepository.findAll();
    }

    public CartItem getById(Long id) {
        return cartItemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy chi tiết giỏ hàng với id = " + id));
    }

    @Transactional
    public CartItem create(CartItem item) {
        Cart cart = resolveCart(item);
        item.setId(null);
        item.setCart(cart);
        return cartItemRepository.save(item);
    }

    @Transactional
    public CartItem update(Long id, CartItem payload) {
        CartItem existing = getById(id);
        existing.setProductId(payload.getProductId());
        existing.setProductName(payload.getProductName());
        existing.setQuantity(payload.getQuantity());
        existing.setUnitPrice(payload.getUnitPrice());

        Long requestedCartId = extractCartId(payload);
        if (requestedCartId != null && (existing.getCart() == null || !Objects.equals(existing.getCart().getId(), requestedCartId))) {
            throw new IllegalArgumentException("Không được chuyển chi tiết sang giỏ khác; hãy xóa rồi tạo mới");
        }

        return cartItemRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        CartItem existing = getById(id);
        Cart cart = existing.getCart();
        if (cart != null) {
            cart.getItems().removeIf(i -> Objects.equals(i.getId(), id));
            cartRepository.save(cart);
        } else {
            cartItemRepository.delete(existing);
        }
    }

    private Cart resolveCart(CartItem item) {
        Long cartId = extractCartId(item);
        if (cartId == null) {
            throw new IllegalArgumentException("cartId không được để trống");
        }
        return cartRepository.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy giỏ hàng với id = " + cartId));
    }

    private Long extractCartId(CartItem item) {
        if (item.getCartId() != null) {
            return item.getCartId();
        }
        if (item.getCart() != null) {
            return item.getCart().getId();
        }
        return null;
    }
}
