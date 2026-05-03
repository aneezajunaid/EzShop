package com.ezshop.app.models;

public class User {
    private String uid;
    private String name;
    private String email;
    private String phone;
    private String avatarUrl;
    private double balance;
    private String address;

    public User() {}

    public User(String uid, String name, String email, String phone) {
        this.uid = uid;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.balance = 0.0;
    }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getFormattedBalance() {
        return String.format("$ %.3f", balance);
    }
}
