package com.example.tastytracks.model;

import android.os.Parcel;
import android.os.Parcelable;

import java.io.Serializable;
import java.util.ArrayList;

public class OrderDetails implements Serializable, Parcelable {

    private String userId;
    private String userName;
    private ArrayList<String> foodItemName;
    private ArrayList<String> foodItemImage;
    private ArrayList<String> foodItemPrice;
    private ArrayList<Integer> foodItemQuantities;
    private String address;
    private String totalPrice;
    private String phoneNumber;
    private boolean orderAccepted;
    private boolean paymentReceived;
    private String itemPushKey;
    private long currentTime;

    public OrderDetails() {
    }

    protected OrderDetails(Parcel in) {
        userId = in.readString();
        userName = in.readString();
        foodItemName = in.createStringArrayList();
        foodItemImage = in.createStringArrayList();
        foodItemPrice = in.createStringArrayList();
        foodItemQuantities = new ArrayList<>();
        in.readList(foodItemQuantities, Integer.class.getClassLoader());
        address = in.readString();
        totalPrice = in.readString();
        phoneNumber = in.readString();
        orderAccepted = in.readByte() != 0;
        paymentReceived = in.readByte() != 0;
        itemPushKey = in.readString();
        currentTime = in.readLong();
    }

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

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(userId);
        dest.writeString(userName);
        dest.writeStringList(foodItemName);
        dest.writeStringList(foodItemImage);
        dest.writeStringList(foodItemPrice);
        dest.writeList(foodItemQuantities);
        dest.writeString(address);
        dest.writeString(totalPrice);
        dest.writeString(phoneNumber);
        dest.writeByte((byte) (orderAccepted ? 1 : 0));
        dest.writeByte((byte) (paymentReceived ? 1 : 0));
        dest.writeString(itemPushKey);
        dest.writeLong(currentTime);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Parcelable.Creator<OrderDetails> CREATOR = new Parcelable.Creator<OrderDetails>() {
        @Override
        public OrderDetails createFromParcel(Parcel in) {
            return new OrderDetails(in);
        }

        @Override
        public OrderDetails[] newArray(int size) {
            return new OrderDetails[size];
        }
    };

    // Getters and setters for each field (optional, based on your need)

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public ArrayList<String> getFoodItemName() {
        return foodItemName;
    }

    public void setFoodItemName(ArrayList<String> foodItemName) {
        this.foodItemName = foodItemName;
    }

    public ArrayList<String> getFoodItemImage() {
        return foodItemImage;
    }

    public void setFoodItemImage(ArrayList<String> foodItemImage) {
        this.foodItemImage = foodItemImage;
    }

    public ArrayList<String> getFoodItemPrice() {
        return foodItemPrice;
    }

    public void setFoodItemPrice(ArrayList<String> foodItemPrice) {
        this.foodItemPrice = foodItemPrice;
    }

    public ArrayList<Integer> getFoodItemQuantities() {
        return foodItemQuantities;
    }

    public void setFoodItemQuantities(ArrayList<Integer> foodItemQuantities) {
        this.foodItemQuantities = foodItemQuantities;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(String totalPrice) {
        this.totalPrice = totalPrice;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public boolean isOrderAccepted() {
        return orderAccepted;
    }

    public void setOrderAccepted(boolean orderAccepted) {
        this.orderAccepted = orderAccepted;
    }

    public boolean isPaymentReceived() {
        return paymentReceived;
    }

    public void setPaymentReceived(boolean paymentReceived) {
        this.paymentReceived = paymentReceived;
    }

    public String getItemPushKey() {
        return itemPushKey;
    }

    public void setItemPushKey(String itemPushKey) {
        this.itemPushKey = itemPushKey;
    }

    public long getCurrentTime() {
        return currentTime;
    }

    public void setCurrentTime(long currentTime) {
        this.currentTime = currentTime;
    }
}

