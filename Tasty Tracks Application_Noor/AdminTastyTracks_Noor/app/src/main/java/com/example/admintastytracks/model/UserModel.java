package com.example.admintastytracks.model;

public class UserModel {
    public String name;
    public String email;
    public String password;
    public String number;
    public String address;

    public UserModel() {
        // Default constructor required for calls to DataSnapshot.getValue(UserModel.class)
    }

    public UserModel(String name, String email, String password) {
        this.name = name;
        this.email = email;
        this.password = password;
    }

    public UserModel(String name, String email, String password, String number, String address) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.number = number;
        this.address = address;
    }
}
