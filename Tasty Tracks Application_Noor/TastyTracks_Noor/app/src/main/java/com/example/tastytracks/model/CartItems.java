package com.example.tastytracks.model;


public class CartItems {
    private String foodName;
    private String foodPrice;
    private String foodDescription;
    private String foodImage;
    private Integer foodQuantity;
    private String foodIngredient;

    // No-argument constructor
    public CartItems() {
        // Required empty constructor
    }

    // Parameterized constructor
    public CartItems(String foodName, String foodPrice, String foodDescription, String foodImage, Integer foodQuantity, String foodIngredient) {
        this.foodName = foodName;
        this.foodPrice = foodPrice;
        this.foodDescription = foodDescription;
        this.foodImage = foodImage;
        this.foodQuantity = foodQuantity;
        this.foodIngredient = foodIngredient;
    }

    // Getter and setter methods
    public String getFoodName() {
        return foodName;
    }

    public void setFoodName(String foodName) {
        this.foodName = foodName;
    }

    public String getFoodPrice() {
        return foodPrice;
    }

    public void setFoodPrice(String foodPrice) {
        this.foodPrice = foodPrice;
    }

    public String getFoodDescription() {
        return foodDescription;
    }

    public void setFoodDescription(String foodDescription) {
        this.foodDescription = foodDescription;
    }

    public String getFoodImage() {
        return foodImage;
    }

    public void setFoodImage(String foodImage) {
        this.foodImage = foodImage;
    }

    public Integer getFoodQuantity() {
        return foodQuantity;
    }

    public void setFoodQuantity(Integer foodQuantity) {
        this.foodQuantity = foodQuantity;
    }

    public String getFoodIngredient() {
        return foodIngredient;
    }

    public void setFoodIngredient(String foodIngredient) {
        this.foodIngredient = foodIngredient;
    }
}
