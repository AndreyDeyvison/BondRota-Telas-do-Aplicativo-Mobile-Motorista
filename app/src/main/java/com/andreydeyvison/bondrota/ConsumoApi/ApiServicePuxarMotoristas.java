package com.andreydeyvison.bondrota.ConsumoApi;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.PUT;
import retrofit2.http.Path;

public interface ApiServicePuxarMotoristas {


    @GET("motoristas")
    Call<List<Motorista>> buscarTodosMotoristas();

    @GET("motoristas/{id}")
    Call<Motorista> buscarMotoristaPorId(@Path("id") int idMotorista);

}