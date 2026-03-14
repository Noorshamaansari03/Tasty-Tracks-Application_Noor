package com.example.tastytracks.model;

public class UserModel {
    private String name;
    private String email;
    private String address;
    private String number;
    private String password;

    // Default constructor required for calls to DataSnapshot.getValue(UserModel.class)
    public UserModel() {
    }

    public UserModel(String name, String email, String address, String number, String password) {
        this.name = name;
        this.email = email;
        this.address = address;
        this.number = number;
        this.password = password;
    }

    public UserModel(String userName, String userEmail, String userPassword) {
    }

    // Getter methods
    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getAddress() {
        return address;
    }

    public String getNumber() {
        return number;
    }

    public String getPassword() {
        return password;
    }

    // Setter methods
    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
