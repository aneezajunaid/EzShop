package com.ezshop.app.utils;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class SeedData {

    public static void seedProductsIfEmpty(FirebaseFirestore db) {
        db.collection(FirebaseHelper.COLLECTION_PRODUCTS)
                .limit(1)
                .get()
                .addOnSuccessListener(snapshot -> {
                    if (snapshot.isEmpty()) {
                        seedProducts(db);
                    }
                });
    }

    private static void seedProducts(FirebaseFirestore db) {
        String[][] products = {
                {"Xiamo 11T",      "407.70", "Smartphone",  "North Jakarta", "4.8", "250",
                        "New", "500 Gram", "Android OS", "XIAOMO",
                        "The Xiaomi 11T is a powerful mid-range smartphone featuring a 120Hz AMOLED display, Dimensity 1200-Ultra chip, and 67W HyperCharge. Perfect for gaming and multimedia.", "true", "false"},
                {"Macbook Pro M1", "1203.00","Laptop",      "South Jakarta", "4.9", "180",
                        "New", "1400 Gram","macOS",      "Apple Store",
                        "Apple MacBook Pro with M1 chip delivers extraordinary performance in a thin and light design. Features 16-core GPU, 8-core CPU and all-day battery life.", "false", "true"},
                {"Redmi 9A",       "348.00", "Smartphone",  "South Jakarta", "4.7", "320",
                        "New", "450 Gram", "Android OS", "Xiaomi Official",
                        "Redmi 9A sports a 6.53-inch HD+ display, 5000mAh battery, and 13MP camera. Great value for money smartphone.", "true", "false"},
                {"Panacom 2T",     "508.42", "Monitor",     "West Jakarta",  "4.8", "95",
                        "New", "3200 Gram","Windows",    "Panacom Store",
                        "Panacom 2T monitor features 4K Ultra HD resolution, 144Hz refresh rate, and HDR support for immersive viewing experience.", "false", "true"},
                {"Asus ROG G15",   "1499.00","Laptop",      "Central Jakarta","4.9","78",
                        "New", "2200 Gram","Windows 11", "Asus Official",
                        "ASUS ROG G15 gaming laptop powered by AMD Ryzen 9, RTX 3070, 165Hz display. Built for competitive gaming.", "true", "true"},
                {"Samsung Galaxy S23","799.00","Smartphone","East Jakarta",  "4.8", "420",
                        "New", "480 Gram", "Android OS", "Samsung Store",
                        "Samsung Galaxy S23 features Snapdragon 8 Gen 2, 50MP triple camera, and an all-day battery with fast charging.", "true", "false"},
                {"LG UltraWide 34","650.00", "Monitor",     "South Jakarta", "4.7", "60",
                        "New", "4100 Gram","Universal",  "LG Official",
                        "LG UltraWide 34-inch monitor with IPS display, 100Hz refresh rate, and USB-C connectivity for productivity.", "false", "true"},
                {"Dell XPS 15",    "1350.00","Laptop",      "North Jakarta", "4.9", "110",
                        "New", "1860 Gram","Windows 11", "Dell Official",
                        "Dell XPS 15 packs a 15.6-inch OLED display, 12th Gen Intel Core i7, and NVIDIA RTX 3050 Ti in a sleek chassis.", "false", "true"},
        };

        String[] colorSets = {
                "White,Black,Blue", "Silver,Space Gray", "Black,White",
                "Black,Silver", "Black,Eclipse Gray", "Phantom Black,Cream,Green",
                "White,Silver", "Platinum,Black"
        };

        for (int i = 0; i < products.length; i++) {
            String[] p = products[i];
            Map<String, Object> product = new HashMap<>();
            product.put("name",        p[0]);
            product.put("price",       Double.parseDouble(p[1]));
            product.put("category",    p[2]);
            product.put("location",    p[3]);
            product.put("rating",      Double.parseDouble(p[4]));
            product.put("soldCount",   Integer.parseInt(p[5]));
            product.put("condition",   p[6]);
            product.put("weight",      p[7]);
            product.put("storefront",  p[8]);
            product.put("storeName",   p[9]);
            product.put("description", p[10]);
            product.put("isTrending",  Boolean.parseBoolean(p[11]));
            product.put("isBestSeller",Boolean.parseBoolean(p[12]));
            product.put("imageUrl",    "");
            product.put("colors",      Arrays.asList(colorSets[i].split(",")));

            db.collection(FirebaseHelper.COLLECTION_PRODUCTS).add(product);
        }

        seedReviews(db);
    }

    private static void seedReviews(FirebaseFirestore db) {
        db.collection(FirebaseHelper.COLLECTION_PRODUCTS)
                .get()
                .addOnSuccessListener(snapshot -> {
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {  // ✅ fixed
                        String productId = doc.getId();
                        Map<String, Object> r1 = new HashMap<>();
                        r1.put("productId",    productId);
                        r1.put("reviewerName", "Achmed");
                        r1.put("rating",       4.0);
                        r1.put("comment",      "The item is original. Sealed packaging. Specifications match. There is an official guarantee. Appropriate equipment. Color to order. The stuff is smooth. The seller is very friendly.");
                        r1.put("date",         "Feb 2022");

                        Map<String, Object> r2 = new HashMap<>();
                        r2.put("productId",    productId);
                        r2.put("reviewerName", "Sonya");
                        r2.put("rating",       3.5);
                        r2.put("comment",      "The item is original. Sealed packaging. Specifications match. There is an official guarantee. Appropriate equipment. Color to order. The stuff is smooth. The seller is very friendly.");
                        r2.put("date",         "Jan 2022");

                        db.collection(FirebaseHelper.COLLECTION_REVIEWS).add(r1);
                        db.collection(FirebaseHelper.COLLECTION_REVIEWS).add(r2);
                    }
                });
    }
}