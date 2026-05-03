package com.ezshop.app.models;

import java.util.Date;
import java.util.List;

public class Order {
    private String id;
    private String userId;
    private List<CartItem> items;
    private double totalAmount;
    private String shippingAddress;
    private String paymentMethod;
    private String promoCode;
    private double discount;
    private String status;
    private Date createdAt;
    private String firstProductName;
    private String firstProductImage;

    public Order() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public List<CartItem> getItems() { return items; }
    public void setItems(List<CartItem> items) { this.items = items; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public String getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getPromoCode() { return promoCode; }
    public void setPromoCode(String promoCode) { this.promoCode = promoCode; }

    public double getDiscount() { return discount; }
    public void setDiscount(double discount) { this.discount = discount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public String getFirstProductName() { return firstProductName; }
    public void setFirstProductName(String firstProductName) { this.firstProductName = firstProductName; }

    public String getFirstProductImage() { return firstProductImage; }
    public void setFirstProductImage(String firstProductImage) { this.firstProductImage = firstProductImage; }

    public String getFormattedTotal() {
        return String.format("$ %.2f", totalAmount);
    }
}
