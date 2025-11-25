package com.andreydeyvison.bondrota.ConsumoApi;

import com.google.gson.annotations.SerializedName;

public class Motorista {

    @SerializedName("nome")
    private String nome;

    @SerializedName("cpf")
    private String cpf;

    @SerializedName("telefone")
    private String telefone;

    @SerializedName("data_de_nascimento")
    private String dataDeNascimento;

    // Construtor (opcional, mas útil)
    // ...

    // Getters
    public String getNome() { return nome; }
    public String getCpf() { return cpf; }
    public String getTelefone() { return telefone; }
    public String getDataDeNascimento() { return dataDeNascimento; }
}
