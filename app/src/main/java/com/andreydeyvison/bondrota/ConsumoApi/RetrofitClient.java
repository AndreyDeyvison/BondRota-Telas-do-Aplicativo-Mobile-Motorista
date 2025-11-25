package com.andreydeyvison.bondrota.ConsumoApi;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    private static final String BASE_URL = "https://api-bondrota.onrender.com/";
    private static Retrofit retrofit = null;

    public static ApiServicePuxarMotoristas getApiService() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create()) // Adiciona o conversor Gson
                    .build();
        }
        return retrofit.create(ApiServicePuxarMotoristas.class);
    }
}
