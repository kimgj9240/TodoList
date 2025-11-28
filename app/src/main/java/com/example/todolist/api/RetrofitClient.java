package com.example.todolist.api;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {
    // 가상머신의 경우 10.0.2.2 = localhost
    // 실제 기기의 경우 기기의 내부 IP ex) 192.168.0.x
    private static final String BASE_URL = "http://192.168.0.6:8080/";
    private static Retrofit retrofit = null;

    public static TodoApiService getApiService(){
        if (retrofit == null){
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit.create(TodoApiService.class);
    }
}
