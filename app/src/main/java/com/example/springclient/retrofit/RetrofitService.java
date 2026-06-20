package com.example.springclient.retrofit;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitService {

  private Retrofit retrofit;

  public RetrofitService() {
    retrofit = new Retrofit.Builder()
            .baseUrl("http://192.168.1.6:8080") // emulator
            .addConverterFactory(GsonConverterFactory.create())
            .build();
  }

  public Retrofit getRetrofit() {
    return retrofit;
  }
}