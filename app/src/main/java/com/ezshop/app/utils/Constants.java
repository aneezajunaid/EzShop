package com.ezshop.app.utils;

public class Constants {
    public static final String EXTRA_PRODUCT_ID = "product_id";
    public static final String EXTRA_CATEGORY = "category";
    public static final String PROMO_CODE = "EZLHAPPYS";
    public static final double PROMO_DISCOUNT = 0.20;

    public static final String[] CATEGORIES = {
        "Laptop", "Smartphone", "Monitor", "Computer", "Tablet", "Accessories"
    };

    public static final String[] TRENDING_SEARCHES = {
        "Asus ROG", "Asus Zenbook", "Macbook Air M2", "MSI Creator",
        "Macbook Pro", "Optix MEG381CG"
    };

    public static final String ORDER_STATUS_PENDING = "Pending";
    public static final String ORDER_STATUS_PROCESSING = "Processing";
    public static final String ORDER_STATUS_SHIPPED = "Shipped";
    public static final String ORDER_STATUS_DELIVERED = "Delivered";
    public static final String ORDER_STATUS_CANCELLED = "Cancelled";

    public static final String PAYMENT_EZPAY = "Ezpay";
    public static final String PAYMENT_BCA = "BCA";
    public static final String PAYMENT_PAYPAL = "Paypal";
}
