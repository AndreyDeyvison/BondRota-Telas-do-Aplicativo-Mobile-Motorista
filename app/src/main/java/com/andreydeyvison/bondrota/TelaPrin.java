package com.andreydeyvison.bondrota;

import android.content.Context;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Looper;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;

import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;

public class TelaPrin extends AppCompatActivity {

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;
    private static final String TAG = "TelaPrin";

    private String motoristaId;

    // Componentes de Localização
    private FusedLocationProviderClient fusedLocationClient;
    private LocationRequest locationRequest;
    private LocationCallback locationCallback;

    private final int REQUEST_PERMISSIONS_REQUEST_CODE = 1;
    private MapView map = null;
    private MyLocationNewOverlay myLocationOverlay;

    // Componentes do Firebase
    private DatabaseReference databaseReference;

    // Componente de UI
    private Button botaoPrin;
    boolean isTransmitting;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tela_prin);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        //Mostra localização no mapa, sem o fire base

        // Pega a política de usuário
        Context context = getApplicationContext();
        Configuration.getInstance().load(context, PreferenceManager.getDefaultSharedPreferences(context));

        //Inicializando a MapView
        map = findViewById(R.id.mapView);
        map.setTileSource(TileSourceFactory.MAPNIK); // Define o provedor de tiles

        // Configurações básicas do mapa
        map.setBuiltInZoomControls(true); // Controles de zoom
        map.setMultiTouchControls(true); // Zoom por toque

        // Adiciona o Overlay de Localização
        GpsMyLocationProvider locationProvider = new GpsMyLocationProvider(context);
        myLocationOverlay = new MyLocationNewOverlay(locationProvider, map);


        map.getOverlays().add(myLocationOverlay);

        // Defina uma localização padrão
        IMapController mapController = map.getController();
        mapController.setZoom(16.0);
        GeoPoint startPoint = new GeoPoint(-23.5505, -46.6333); // São Paulo
        mapController.setCenter(startPoint);

        //Verifica as permissões para a funcionalidade completa do mapa
        checkPermissionsForMapAndLocation();


        //--------------------------------

        //Envia dados para o Firebase
        botaoPrin = findViewById(R.id.botaoPrin);

        String cpfMotora = getIntent().getStringExtra("CPF_MOTORISTA");
        motoristaId = cpfMotora;

        if (motoristaId == null || motoristaId.isEmpty()) {
            Toast.makeText(this, "Erro: ID do motorista não encontrado. Faça o login novamente.", Toast.LENGTH_LONG).show();
            return;
        }


        databaseReference = FirebaseDatabase.getInstance().getReference("rotas_ativas");

        // Inicializa o Fused Location Provider
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Configurações da Requisição de Localização
        setupLocationRequest();

        // Configura o Callback que receberá as atualizações de localização
        setupLocationCallback();

        // Configura o Botão
        botaoPrin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isTransmitting) {
                    stopLocationTransmission();
                } else {
                    startLocationTransmission();
                }
            }
        });
    }

    // Configura os parâmetros de requisição de localização (frequência e precisão)
    private void setupLocationRequest() {
        locationRequest = LocationRequest.create();
        locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY); // Alta precisão (GPS)
        locationRequest.setInterval(5000); // Intervalo desejado (5 segundos)
        locationRequest.setFastestInterval(2000); // Intervalo mais rápido para outras apps
    }

    // Define o que fazer quando uma nova localização é recebida
    private void setupLocationCallback() {
        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                for (Location location : locationResult.getLocations()) {
                    // Chama a função principal para enviar ao Firebase
                    sendLocationToFirebase(location);
                }
            }
        };
    }

    // Inicia a transmissão da localização
    private void startLocationTransmission() {
        // Verifica Permissões
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // Se a permissão não foi dada, solicita ao usuário
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
            return;
        }

        // Inicia as Atualizações
        fusedLocationClient.requestLocationUpdates(locationRequest,
                locationCallback,
                Looper.getMainLooper());

        isTransmitting = true;
        botaoPrin.setText("Parar Transmissão");
        Toast.makeText(this, "Transmissão de localização iniciada!", Toast.LENGTH_SHORT).show();
        Log.d(TAG, "Transmissão iniciada para o Motorista ID: " + motoristaId);
    }

    // Para a transmissão da localização
    private void stopLocationTransmission() {
        // 1. Remove o listener de localização do Fused Location Provider
        fusedLocationClient.removeLocationUpdates(locationCallback);

        // 2. Remove o nó do motorista do Firebase para indicar que ele está offline
        databaseReference.child(motoristaId).removeValue();

        isTransmitting = false;
        botaoPrin.setText("Começar Transmissão");
        Toast.makeText(this, "Transmissão de localização parada.", Toast.LENGTH_SHORT).show();
        Log.d(TAG, "Transmissão parada. Nó removido do Firebase.");
    }


    // Envia as coordenadas para o nó específico do motorista no Firebase
    private void sendLocationToFirebase(Location location) {
        if (!isTransmitting) {
            return; // Não envia se a transmissão estiver desligada
        }

        // Objeto Map que será salvo no Firebase
        Map<String, Object> locationUpdate = new HashMap<>();
        locationUpdate.put("latitude", location.getLatitude());
        locationUpdate.put("longitude", location.getLongitude());
        locationUpdate.put("timestamp", ServerValue.TIMESTAMP); // Timestamp do Servidor Firebase

        // Define o valor no nó específico do motorista
        databaseReference.child(motoristaId).setValue(locationUpdate) //motoristaId é o cpf do motorista
                .addOnSuccessListener(aVoid -> {
                    Log.i(TAG, "Localização enviada: Lat=" + location.getLatitude() + ", Lng=" + location.getLongitude());
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Falha ao enviar localização para o Firebase", e);
                });
    }


    //----------------------------------------

    // Metodos para o Mapa:
    private void checkPermissionsForMapAndLocation() {
        // Permissões necessárias: WRITE_EXTERNAL_STORAGE (para cache de tiles) e ACCESS_FINE_LOCATION
        final String[] permissions = new String[]{
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
                Manifest.permission.ACCESS_FINE_LOCATION,
        };

        // Solicita as permissões usando o método utilitário do osmdroid
        requestPermissionsIfNecessary(permissions);
    }

    // Utilitário de permissões do osmdroid
    private void requestPermissionsIfNecessary(String[] permissions) {
        List<String> permissionsToRequest = new ArrayList<>();
        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                // Permissão não concedida, adicione à lista de solicitação
                permissionsToRequest.add(permission);
            }
        }
        if (!permissionsToRequest.isEmpty()) {
            ActivityCompat.requestPermissions(this,
                    permissionsToRequest.toArray(new String[0]),
                    REQUEST_PERMISSIONS_REQUEST_CODE);
        } else {
            // Se as permissões já estiverem concedidas, ative o meu local
            activateMyLocation();
        }
    }

    // Ativa a camada de 'Meu Local' e centraliza o mapa (se já não estiver centralizado)
    private void activateMyLocation() {
        if (myLocationOverlay != null) {
            myLocationOverlay.enableMyLocation();
            myLocationOverlay.enableFollowLocation(); // O mapa segue sua localização

            // Centraliza o mapa na primeira localização
            if (myLocationOverlay.isMyLocationEnabled() && myLocationOverlay.getLastFix() != null) {
                GeoPoint lastFix = new GeoPoint(myLocationOverlay.getLastFix());
                map.getController().animateTo(lastFix);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        // Primeiro, chama a implementação original para lidar com a permissão de transmissão
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        // rata o resultado das permissões do osmdroid
        if (requestCode == REQUEST_PERMISSIONS_REQUEST_CODE) {
            // Verifica se a permissão de localização foi concedida
            boolean locationGranted = false;
            for (int i = 0; i < permissions.length; i++) {
                if (permissions[i].equals(Manifest.permission.ACCESS_FINE_LOCATION) && grantResults[i] == PackageManager.PERMISSION_GRANTED) {
                    locationGranted = true;
                }
            }

            if (locationGranted) {
                activateMyLocation();
            } else {
                Toast.makeText(this, "Permissão de localização negada para o mapa.", Toast.LENGTH_LONG).show();
            }

            // Revalida o mapa após a concessão/negação de permissões
            map.invalidate();
        }

        // Trata o resultado das permissões de transmissão (seu código original)
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permissão concedida, inicia a transmissão
                startLocationTransmission();
            } else {
                // Permissão negada
                Toast.makeText(this, "Permissão de localização é necessária para transmitir.", Toast.LENGTH_LONG).show();
                botaoPrin.setText("Começar Transmissão");
            }
        }

    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recarrega o mapa e a localização
        map.onResume();
        if (myLocationOverlay != null) {
            myLocationOverlay.enableMyLocation();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Pausa o mapa e a localização
        map.onPause();
        if (myLocationOverlay != null) {
            myLocationOverlay.disableMyLocation();
        }
    }

    // Para de trasnmitir/mostrar quando fechar o app
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (isTransmitting) {
            stopLocationTransmission();
        }
        if (map != null) {
            map.onDetach();
        }
    }


}
