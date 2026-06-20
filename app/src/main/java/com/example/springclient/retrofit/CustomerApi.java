package com.example.springclient.retrofit;

import com.example.springclient.model.Customer;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface CustomerApi {

  @GET("/customers/get/all")
  Call<List<Customer>> getAllCustomers();

  @POST("/customers/add")
  Call<Customer> save(@Body Customer customer);
}