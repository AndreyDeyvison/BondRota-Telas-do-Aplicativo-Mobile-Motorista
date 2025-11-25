package com.andreydeyvison.bondrota;


import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.widget.EditText;

import com.andreydeyvison.bondrota.ConsumoApi.ApiServicePuxarMotoristas;
import com.andreydeyvison.bondrota.ConsumoApi.Motorista;
import com.andreydeyvison.bondrota.ConsumoApi.RetrofitClient;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TelaLogin extends AppCompatActivity {

    TextView telaBranca;
    ImageView nuvemAzulClaro,nuvemAzulEscuro,nuvemBranca,onibus;

    Spinner spinner;
    EditText editTextUsuario;
    EditText editTextSenha;
    AppCompatButton botaoLogin;

    Snackbar snackbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.login), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;

        });

        editTextUsuario = findViewById(R.id.editTextUsuario);
        editTextSenha = findViewById(R.id.editTextSenha);
        botaoLogin = findViewById(R.id.botaoLogin);

        botaoLogin.setOnClickListener(v -> realizarLogin());



        //Animações
        telaBranca = findViewById(R.id.tela_branca);

        telaBranca.setAlpha(1);
        telaBranca.animate().alpha(0).setDuration(700).start();

        nuvemAzulEscuro = findViewById(R.id.nuvemAzulEscuro);
        nuvemAzulClaro = findViewById(R.id.nuvemAzulClaro);
        nuvemBranca = findViewById(R.id.nuvemBranca);
        onibus = findViewById(R.id.onibus);

        onibus.setTranslationX(1000);
        onibus.animate().translationX(0).setDuration(700).start();

        nuvemBranca.setTranslationX(1500);
        nuvemBranca.animate().translationX(0).setDuration(1000).start();

        nuvemAzulEscuro.setTranslationX(-1500);
        nuvemAzulEscuro.animate().translationX(0).setDuration(1000).setStartDelay(200).start();

        nuvemAzulClaro.setTranslationX(1500);
        nuvemAzulClaro.animate().translationX(0).setDuration(1000).setStartDelay(400).start();


    }

    private void realizarLogin() {
        final String cpf = editTextUsuario.getText().toString().trim();
        final String dataNascimento = editTextSenha.getText().toString().trim();

        if (cpf.isEmpty() || dataNascimento.isEmpty()) {
            snackbar.make(findViewById(android.R.id.content), "Preencha todos os campos.", Snackbar.LENGTH_LONG).setTextColor(getResources().getColor(android.R.color.black)).setBackgroundTint(getResources().getColor(android.R.color.white)).show();
            return;
        }

        if(dataNascimento.contains("/") || dataNascimento.contains("-")){
            snackbar.make(findViewById(android.R.id.content), "Senha Inválida", Snackbar.LENGTH_LONG).setTextColor(getResources().getColor(android.R.color.black)).setBackgroundTint(getResources().getColor(android.R.color.white)).show();
            return;
        }

        if(!(dataNascimento.length() == 8)){
            snackbar.make(findViewById(android.R.id.content), "Senha Inválida", Snackbar.LENGTH_LONG).setTextColor(getResources().getColor(android.R.color.black)).setBackgroundTint(getResources().getColor(android.R.color.white)).show();
            return;
        }


        ApiServicePuxarMotoristas apiService = RetrofitClient.getApiService();

        // chamada API
        Call<List<Motorista>> call = apiService.buscarTodosMotoristas();

        // Executar a chamada de forma assíncrona
        call.enqueue(new Callback<List<Motorista>>() {
            @Override
            public void onResponse(Call<List<Motorista>> call, Response<List<Motorista>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Motorista> listaMotoristas = response.body();
                    Motorista motoristaEncontrado = null;

                    // Lógica de Validação: Procurar o motorista pelo CPF
                    for (Motorista motorista : listaMotoristas) {
                        if (motorista.getCpf().equals(cpf)) {
                            motoristaEncontrado = motorista;
                            break;
                        }
                    }

                    //Se achou o aluno pelo CPF
                    if (motoristaEncontrado != null) {

                        String dataNascFormatada = formatarData(dataNascimento);

                        if (motoristaEncontrado.getDataDeNascimento().equals(dataNascFormatada)) {

                            irParaProximaTela(motoristaEncontrado);

                        } else {
                            // Senha (Data de Nascimento) incorreta
                            snackbar.make(findViewById(android.R.id.content), "Usuário ou Senha.", Snackbar.LENGTH_LONG).setTextColor(getResources().getColor(android.R.color.black)).setBackgroundTint(getResources().getColor(android.R.color.white)).show();
                        }
                    } else {
                        // CPF não encontrado
                        snackbar.make(findViewById(android.R.id.content), "Usuário ou Senha Inválidos.", Snackbar.LENGTH_LONG).setTextColor(getResources().getColor(android.R.color.black)).setBackgroundTint(getResources().getColor(android.R.color.white)).show();

                    }
                } else {
                    snackbar.make(findViewById(android.R.id.content), "Erro ao Buscar Dados.", Snackbar.LENGTH_LONG).setTextColor(getResources().getColor(android.R.color.black)).setBackgroundTint(getResources().getColor(android.R.color.white)).show();
                }
            }

            @Override
            public void onFailure(Call<List<Motorista>> call, Throwable t) {
                // Erro de rede (ex: sem internet)
                snackbar.make(findViewById(android.R.id.content), "Erro de Rede.", Snackbar.LENGTH_LONG).setTextColor(getResources().getColor(android.R.color.black)).setBackgroundTint(getResources().getColor(android.R.color.white)).show();
            }
        });
    }


    private String formatarData(String dataDDMMYYYY) {

        String dia = dataDDMMYYYY.substring(0, 2);
        String mes = dataDDMMYYYY.substring(2, 4);
        String ano = dataDDMMYYYY.substring(4, 8);

        return ano + "-" + mes + "-" + dia;
    }


    private void irParaProximaTela(Motorista motorista) {

        Intent intent = new Intent(TelaLogin.this, TelaPrin.class);

        intent.putExtra("CPF_MOTORISTA", motorista.getCpf());
        intent.putExtra("NOME_MOTORISTA", motorista.getNome());

        startActivity(intent);
        finish();
    }

}