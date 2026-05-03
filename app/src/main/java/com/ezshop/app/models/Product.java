package com.ezshop.app.models;

import java.util.List;

public class Product {
    private String id;
    private String name;
    private double price;
    private String imageUrl;
    private List<String> imageUrls;
    private String category;
    private double rating;
    private int soldCount;
    private String location;
    private String description;
    private String condition;
    private String weight;
    private String storefront;
    private String storeId;
    private String storeName;
    private List<String> colors;
    private boolean isTrending;
    private boolean isBestSeller;

    public Product() {}

    public Product(String id, String name, double price, String imageUrl, String category,
                   double rating, int soldCount, String location) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.imageUrl = imageUrl;
        this.category = category;
        this.rating = rating;
        this.soldCount = soldCount;
        this.location = location;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public List<String> getImageUrls() { return imageUrls; }
    public void setImageUrls(List<String> imageUrls) { this.imageUrls = imageUrls; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public int getSoldCount() { return soldCount; }
    public void setSoldCount(int soldCount) { this.soldCount = soldCount; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }

    public String getWeight() { return weight; }
    public void setWeight(String weight) { this.weight = weight; }

    public String getStorefront() { return storefront; }
    public void setStorefront(String storefront) { this.storefront = storefront; }

    public String getStoreId() { return storeId; }
    public void setStoreId(String storeId) { this.storeId = storeId; }

    public String getStoreName() { return storeName; }
    public void setStoreName(String storeName) { this.storeName = storeName; }

    public List<String> getColors() { return colors; }
    public void setColors(List<String> colors) { this.colors = colors; }

    public boolean isTrending() { return isTrending; }
    public void setTrending(boolean trending) { isTrending = trending; }

    public boolean isBestSeller() { return isBestSeller; }
    public void setBestSeller(boolean bestSeller) { isBestSeller = bestSeller; }

    public String getFormattedPrice() {
        return String.format("$ %.2f", price);
    }

    public String getFormattedRating() {
        return String.format("%.1f | Sold %d+", rating, soldCount);
    }
}
