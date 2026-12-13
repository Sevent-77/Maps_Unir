package com.example.mapsunir;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.ArrayList;
import java.util.Locale;

public class MapsActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private ImageView imageBussola;
    private TextView textBussola, textTitulo, textCategoria, textDescricao, textCoordenadas, textEndereco;
    private Spinner spinnerFiltro;
    private Button buttonLocalizacao, buttonFechar, buttonExcluir;
    private LinearLayout layoutDetalhes;

    private PreferencesHelper preferencesHelper;
    private BussolaHelper bussolaHelper;
    private ArrayList<Ponto> listaPontos;
    private Ponto pontoSelecionado;
    private String filtroAtual = "Todos";

    private String categorias[] = {"Rampa", "Elevador", "Obstáculo"};
    private String opcoesFiltro[] = {"Todos", "Rampa", "Elevador", "Obstáculo"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_maps);

        WindowInsetsControllerCompat insetsController = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        insetsController.setAppearanceLightStatusBars(true);
        insetsController.setAppearanceLightNavigationBars(true);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        imageBussola = findViewById(R.id.imageBussola);
        textBussola = findViewById(R.id.textBussola);
        spinnerFiltro = findViewById(R.id.spinnerFiltro);
        buttonLocalizacao = findViewById(R.id.buttonLocalizacao);
        buttonFechar = findViewById(R.id.buttonFechar);
        buttonExcluir = findViewById(R.id.buttonExcluir);
        layoutDetalhes = findViewById(R.id.layoutDetalhes);
        textTitulo = findViewById(R.id.textTitulo);
        textCategoria = findViewById(R.id.textCategoria);
        textDescricao = findViewById(R.id.textDescricao);
        textCoordenadas = findViewById(R.id.textCoordenadas);
        textEndereco = findViewById(R.id.textEndereco);

        preferencesHelper = new PreferencesHelper(this);
        listaPontos = preferencesHelper.carregarPontos();
        bussolaHelper = new BussolaHelper(this, imageBussola, textBussola);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, opcoesFiltro);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFiltro.setAdapter(adapter);

        spinnerFiltro.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                filtroAtual = opcoesFiltro[position];
                atualizarMarcadores();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        buttonLocalizacao.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                minhaLocalizacao();
            }
        });

        buttonFechar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pontoSelecionado = null;
                layoutDetalhes.setVisibility(View.GONE);
            }
        });

        buttonExcluir.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (pontoSelecionado != null) {
                    new AlertDialog.Builder(MapsActivity.this)
                            .setTitle("Apagar ponto")
                            .setMessage("Deseja apagar \"" + pontoSelecionado.getTitulo() + "\"?")
                            .setPositiveButton("Apagar", (dialog, which) -> {
                                listaPontos.remove(pontoSelecionado);
                                preferencesHelper.salvarPontos(listaPontos);
                                pontoSelecionado = null;
                                layoutDetalhes.setVisibility(View.GONE);
                                atualizarMarcadores();
                            })
                            .setNegativeButton("Cancelar", null)
                            .show();
                }
            }
        });

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        bussolaHelper.registrar();
    }

    @Override
    protected void onPause() {
        super.onPause();
        bussolaHelper.desregistrar();
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setMyLocationButtonEnabled(false);

        LatLng campusUnir = new LatLng(-8.8356, -63.9389);
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(campusUnir, 16f));

        atualizarMarcadores();

        mMap.setOnMapClickListener(new GoogleMap.OnMapClickListener() {
            @Override
            public void onMapClick(@NonNull LatLng latLng) {
                mostrarDialogoCadastro(latLng);
            }
        });

        mMap.setOnMarkerClickListener(new GoogleMap.OnMarkerClickListener() {
            @Override
            public boolean onMarkerClick(@NonNull Marker marker) {
                if (marker.getTag() instanceof Ponto) {
                    mostrarDetalhes((Ponto) marker.getTag());
                }
                return false;
            }
        });
    }

    private void atualizarMarcadores() {
        if (mMap == null) {
            return;
        }

        mMap.clear();

        for (Ponto ponto : listaPontos) {
            if (filtroAtual.equals("Todos") || ponto.getCategoria().equals(filtroAtual)) {
                LatLng pos = new LatLng(ponto.getLatitude(), ponto.getLongitude());
                Marker marker = mMap.addMarker(new MarkerOptions()
                        .position(pos)
                        .title(ponto.getTitulo())
                        .snippet("Categoria: " + ponto.getCategoria())
                        .icon(BitmapDescriptorFactory.defaultMarker(getCorCategoria(ponto.getCategoria()))));

                if (marker != null) {
                    marker.setTag(ponto);
                    if (ponto == pontoSelecionado) {
                        marker.showInfoWindow();
                    }
                }
            }
        }

        if (pontoSelecionado != null && !filtroAtual.equals("Todos")
                && !pontoSelecionado.getCategoria().equals(filtroAtual)) {
            pontoSelecionado = null;
            layoutDetalhes.setVisibility(View.GONE);
        }
    }

    private float getCorCategoria(String categoria) {
        if ("Rampa".equals(categoria)) {
            return BitmapDescriptorFactory.HUE_AZURE;
        } else if ("Elevador".equals(categoria)) {
            return BitmapDescriptorFactory.HUE_GREEN;
        }
        return BitmapDescriptorFactory.HUE_RED;
    }

    private void mostrarDialogoCadastro(LatLng latLng) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_cadastro_ponto, null);

        TextView textCoordenadasDialog = view.findViewById(R.id.textCoordenadasDialog);
        EditText editTitulo = view.findViewById(R.id.editTitulo);
        Spinner spinnerCategoria = view.findViewById(R.id.spinnerCategoria);
        EditText editDescricao = view.findViewById(R.id.editDescricao);

        textCoordenadasDialog.setText(String.format(Locale.US, "Lat: %.5f, Lng: %.5f", latLng.latitude, latLng.longitude));

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categorias);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategoria.setAdapter(adapter);

        new AlertDialog.Builder(this)
                .setTitle("Cadastrar ponto")
                .setView(view)
                .setPositiveButton("Salvar", (dialog, which) -> {
                    String titulo = editTitulo.getText().toString().trim();
                    String categoria = spinnerCategoria.getSelectedItem().toString();
                    String descricao = editDescricao.getText().toString().trim();

                    if (titulo.isEmpty() || descricao.isEmpty()) {
                        Toast.makeText(MapsActivity.this, "Preencha todos os dados!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Ponto novoPonto = new Ponto(titulo, categoria, descricao, latLng.latitude, latLng.longitude);
                    listaPontos.add(novoPonto);
                    preferencesHelper.salvarPontos(listaPontos);

                    if (!filtroAtual.equals("Todos") && !filtroAtual.equals(categoria)) {
                        spinnerFiltro.setSelection(0);
                    } else {
                        atualizarMarcadores();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void mostrarDetalhes(Ponto ponto) {
        pontoSelecionado = ponto;
        textTitulo.setText(ponto.getTitulo());
        textCategoria.setText("Categoria: " + ponto.getCategoria());
        textDescricao.setText("Descrição: " + ponto.getDescricao());
        textCoordenadas.setText(String.format(Locale.US, "Coordenadas: %.5f, %.5f", ponto.getLatitude(), ponto.getLongitude()));
        textEndereco.setText("Endereço: Consultando...");
        layoutDetalhes.setVisibility(View.VISIBLE);

        EnderecoHelper.buscarEndereco(this, ponto.getLatitude(), ponto.getLongitude(), new EnderecoHelper.OnEnderecoListener() {
            @Override
            public void onResultado(String endereco) {
                if (ponto == pontoSelecionado) {
                    textEndereco.setText("Endereço: " + endereco);
                }
            }
        });
    }

    private boolean temPermissaoLocalizacao() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    @SuppressLint("MissingPermission")
    private void minhaLocalizacao() {
        if (mMap == null) {
            return;
        }

        if (!temPermissaoLocalizacao()) {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    },
                    10
            );
            return;
        }

        mMap.setMyLocationEnabled(true);
        LocationManager locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
        if (locationManager == null) {
            return;
        }

        Location location = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
        if (location == null) {
            location = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
        }
        if (location == null) {
            location = locationManager.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER);
        }

        if (location != null) {
            LatLng minhaPosicao = new LatLng(location.getLatitude(), location.getLongitude());
            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(minhaPosicao, 16.5f));
            return;
        }

        String provedor = null;
        if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
            provedor = LocationManager.NETWORK_PROVIDER;
        } else if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            provedor = LocationManager.GPS_PROVIDER;
        }

        if (provedor != null) {
            Toast.makeText(this, "Buscando localização...", Toast.LENGTH_SHORT).show();
            locationManager.requestLocationUpdates(provedor, 0L, 0f, new LocationListener() {
                @Override
                public void onLocationChanged(@NonNull Location loc) {
                    locationManager.removeUpdates(this);
                    LatLng pos = new LatLng(loc.getLatitude(), loc.getLongitude());
                    mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(pos, 16.5f));
                }

                @Override
                public void onStatusChanged(String provider, int status, Bundle extras) {

                }

                @Override
                public void onProviderEnabled(@NonNull String provider) {

                }

                @Override
                public void onProviderDisabled(@NonNull String provider) {

                }
            });
        } else {
            Toast.makeText(this, "Ative o GPS do dispositivo!", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 10) {
            if (temPermissaoLocalizacao()) {
                minhaLocalizacao();
            } else {
                Toast.makeText(this, "Permissão negada. O mapa e o cadastro continuam disponíveis.", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
