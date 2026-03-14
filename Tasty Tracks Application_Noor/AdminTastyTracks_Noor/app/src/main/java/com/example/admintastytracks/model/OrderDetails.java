package com.example.admintastytracks.model;

import java.io.Serializable;
import java.util.ArrayList;

public class OrderDetails implements Serializable {

    private String userId;
    private String userName;
    private ArrayList<String> foodItemName;
    private ArrayList<String> foodItemImage;
    private ArrayList<String> foodItemPrice;
    private ArrayList<Integer> foodItemQuantities;
    private String address;
    private String phoneNumber;
    private long currentTime;
    private String itemPushKey;
    private boolean orderAccepted;
    private boolean paymentReceived;
    private String totalPrice;

    // No-argument constructor required for Firebase
    public OrderDetails() {
        // Default constructor for Firebase
    }

    // Constructor with parameters
    public OrderDetails(
            String userId,
            String userName,
            ArrayList<String> foodItemName,
            ArrayList<String> foodItemImage,
            ArrayList<String> foodItemPrice,
            ArrayList<Integer> foodItemQuantities,
            String address,
            String phoneNumber,
            long currentTime,
            String itemPushKey,
            boolean orderAccepted,
            boolean paymentReceived,
            String totalPrice) {

        this.userId = userId;
        this.userName = userName;
        this.foodItemName = foodItemName;
        this.foodItemImage = foodItemImage;
        this.foodItemPrice = foodItemPrice;
        this.foodItemQuantities = foodItemQuantities;
        this.address = address;
        this.phoneNumber = phoneNumber;
        this.currentTime = currentTime;
        this.itemPushKey = itemPushKey;
        this.orderAccepted = orderAccepted;
        this.paymentReceived = paymentReceived;
        this.totalPrice = totalPrice;
    }

    // Getters
    public String getUserId() {
        return userId;
    }

    public String getUserName() {
        return userName;
    }

    public ArrayList<String> getFoodItemName() {
        return foodItemName;
    }

    public ArrayList<String> getFoodItemImage() {
        return foodItemImage;
    }

    public ArrayList<String> getFoodItemPrice() {
        return foodItemPrice;
    }

    public ArrayList<Integer> getFoodItemQuantities() {
        return foodItemQuantities;
    }

    public String getAddress() {
        return address;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public long getCurrentTime() {
        return currentTime;
    }

    public String getItemPushKey() {
        return itemPushKey;
    }

    public boolean isOrderAccepted() {
        return orderAccepted;
    }

    public boolean isPaymentReceived() {
        return paymentReceived;
    }

    public String getTotalPrice() {
        return totalPrice;
    }

    // Setters
    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public void setFoodItemName(ArrayList<String> foodItemName) {
        this.foodItemName = foodItemName;
    }

    public void setFoodItemImage(ArrayList<String> foodItemImage) {
        this.foodItemImage = foodItemImage;
    }

    public void setFoodItemPrice(ArrayList<String> foodItemPrice) {
        this.foodItemPrice = foodItemPrice;
    }

    public void setFoodItemQuantities(ArrayList<Integer> foodItemQuantities) {
        this.foodItemQuantities = foodItemQuantities;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public void setCurrentTime(long currentTime) {
        this.currentTime = currentTime;
    }

    public void setItemPushKey(String itemPushKey) {
        this.itemPushKey = itemPushKey;
    }

    public void setOrderAccepted(boolean orderAccepted) {
        this.orderAccepted = orderAccepted;
    }

    public void setPaymentReceived(boolean paymentReceived) {
        this.paymentReceived = paymentReceived;
    }

    public void setTotalPrice(String totalPrice) {
        this.totalPrice = totalPrice;
    }
}
