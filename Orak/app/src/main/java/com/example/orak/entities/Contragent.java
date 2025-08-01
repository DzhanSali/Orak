package com.example.orak.entities;

import com.google.gson.annotations.SerializedName;

public class Contragent {

    @SerializedName("contragent")
    private Partner partner;

    public Contragent(Partner partner){
        this.partner = partner;
    }
}
