package com.example.orak.entities;

import com.google.gson.annotations.SerializedName;

public class Partner {

    @SerializedName("Name")
    private String name;
    @SerializedName("Phone")
    private String phoneNumber;
    @SerializedName("Adress")
    private String address;
    @SerializedName("Bulstat")
    private String bulstat;
    @SerializedName("Email")
    private String email;
    @SerializedName("Id")
    private int id;

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getBulstat() {
        return bulstat;
    }

    public void setBulstat(String bulstat) {
        this.bulstat = bulstat;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Partner(String name, String phoneNumber, String address, String bulstat, String email, int id) {
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.address = address;
        this.bulstat = bulstat;
        this.email = email;
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
}
