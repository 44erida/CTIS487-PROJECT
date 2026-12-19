package com.example.ctis487_project.retrofit

import com.example.ctis487_project.DB.Meal
import com.example.ctis487_project.DB.User
import retrofit2.Call
import retrofit2.http.GET

interface ApiService {
    @GET("data.json")
    fun getMeals(): Call<List<Meal>>

    @GET("users.json")
    fun getUsers(): Call<List<User>>
}