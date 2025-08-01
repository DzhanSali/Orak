package com.example.orak.services;

import com.example.orak.entities.Contragent;
import com.example.orak.entities.Partner;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface PartnersAPI {

    @POST("GetContragents")
    Call<List<Partner>> getPartners();

    @POST("UpdateContragents")
    Call<Void> updatePartners(@Body Contragent contragent);
}
