package com.example.orderservice.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Tên khách hàng không được để trống")
    @Size(max = 150, message = "Tên khách hàng tối đa 150 ký tự")
    @Column(name = "customer_name", nullable = false, length = 150)
    private String customerName;

    @Size(max = 20, message = "Số điện thoại tối đa 20 ký tự")
    @Column(name = "customer_phone", length = 20)
    private String customerPhone;

    @Size(max = 300, message = "Địa chỉ giao hàng tối đa 300 ký tự")
    @Column(name = "shipping_address", length = 300)
    private String shippingAddress;

    @Pattern(regexp = "(?i)PENDING|CONFIRMED|SHIPPING|COMPLETED|CANCELLED", message = "Trạng thái không hợp lệ")
    @Size(max = 30, message = "Trạng thái tối đa 30 ký tự")
    @Column(nullable = false, length = 30)
    private String status = "PENDING";

    @Column(name = "inventory_status", length = 20)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String inventoryStatus = "PENDING";

    @Column(name = "inventory_message", length = 500)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String inventoryMessage;

    @Column(name = "inventory_event_id", length = 36)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private String inventoryEventId;

    @DecimalMin(value = "0.0", inclusive = true, message = "Tổng tiền phải lớn hơn hoặc bằng 0")
    @Column(name = "total_amount", nullable = false, precision = 15, scale = 2)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Column(name = "created_at", nullable = false)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private LocalDateTime createdAt;

    @Valid
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JsonIgnoreProperties("order")
    private List<@NotNull @Valid OrderItem> items = new ArrayList<>();

    public Order() {
    }

    public Order(String customerName, String customerPhone, String shippingAddress, String status, BigDecimal totalAmount) {
        this.customerName = customerName;
        this.customerPhone = customerPhone;
        this.shippingAddress = shippingAddress;
        this.status = (status != null && !status.isBlank()) ? status : "PENDING";
        this.totalAmount = totalAmount != null ? totalAmount : BigDecimal.ZERO;
    }

    @PrePersist
    private void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.status == null || this.status.isBlank()) {
            this.status = "PENDING";
        }
        if (this.totalAmount == null) {
            this.totalAmount = BigDecimal.ZERO;
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }

    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getInventoryStatus() { return inventoryStatus; }
    public void setInventoryStatus(String inventoryStatus) { this.inventoryStatus = inventoryStatus; }
    public String getInventoryMessage() { return inventoryMessage; }
    public void setInventoryMessage(String inventoryMessage) { this.inventoryMessage = inventoryMessage; }
    public String getInventoryEventId() { return inventoryEventId; }
    public void setInventoryEventId(String inventoryEventId) { this.inventoryEventId = inventoryEventId; }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }
}
