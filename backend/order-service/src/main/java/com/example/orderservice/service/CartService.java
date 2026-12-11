package com.example.orderservice.service;

import com.example.orderservice.entity.Cart;
import com.example.orderservice.entity.CartItem;
import com.example.orderservice.exception.ResourceNotFoundException;
import com.example.orderservice.repository.CartRepository;
import org.springframework.stereotype.Service;
import com.example.orderservice.client.ProductClient;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CartService {
    private final ProductClient productClient;

    private final CartRepository cartRepository;

    public CartService(CartRepository cartRepository,ProductClient productClient) {
        this.productClient=productClient;
        this.cartRepository = cartRepository;
    }

    public List<Cart> getAll(Long customerId) {
        if (customerId != null) {
            return cartRepository.findByCustomerId(customerId);
        }
        return cartRepository.findAll();
    }

    public Cart getById(Long id) {
        return cartRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy giỏ hàng với id = " + id));
    }

    @Transactional
    public Cart create(Cart cart) {
        cart.setId(null);
        if (cart.getItems() == null) cart.setItems(new java.util.ArrayList<>());
        if (cart.getItems() != null) {
            for (CartItem item : cart.getItems()) {
                var product=productClient.getById(item.getProductId());
                item.setProductName(product.name()); item.setUnitPrice(product.price());
                item.setId(null);
                item.setCart(cart);
            }
        }
        return cartRepository.save(cart);
    }

    @Transactional
    public Cart update(Long id, Cart payload) {
        Cart existing = getById(id);
        existing.setCustomerId(payload.getCustomerId());
        existing.setCustomerName(payload.getCustomerName());

        if (payload.getItems() != null) {
            existing.getItems().clear();
            for (CartItem item : payload.getItems()) {
                var product=productClient.getById(item.getProductId());
                item.setProductName(product.name()); item.setUnitPrice(product.price());
                item.setId(null);
                item.setCart(existing);
                existing.getItems().add(item);
            }
        }

        return cartRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Cart existing = getById(id);
        cartRepository.delete(existing);
    }
}
