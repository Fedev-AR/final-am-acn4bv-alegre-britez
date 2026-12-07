package com.example.parcial_1_am_acn4bv_alegre_britez.network;

import com.example.parcial_1_am_acn4bv_alegre_britez.models.Post;

import retrofit2.Call;
import retrofit2.http.GET;

public interface ApiService {
    @GET("posts/1")
    Call<Post> obtenerPost();

}
