package com.example.telequiz;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class SeleccionTematicaActivity extends AppCompatActivity {
    private TextView tvNombreApp, tvNombreJugador;
    private Button btnVolver, btnPerfil, btnRedes, btnCiberseguridad, btnMicroondas;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seleccion_tematica);

        inicializarVistas();
        configurarListeners();
        cargarDatosJugador();
    }

    private void inicializarVistas() {
        tvNombreApp = findViewById(R.id.tvNombreApp);
        tvNombreJugador = findViewById(R.id.tvNombreJugador);
        btnVolver = findViewById(R.id.btnVolver);
        btnPerfil = findViewById(R.id.btnPerfil);
        btnRedes = findViewById(R.id.btnRedes);
        btnCiberseguridad = findViewById(R.id.btnCiberseguridad);
        btnMicroondas = findViewById(R.id.btnMicroondas);
    }

    private void configurarListeners() {
        btnVolver.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Volver a la pantalla de inicio
                finish();
            }
        });

        btnPerfil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(SeleccionTematicaActivity.this, PerfilEstadisticasActivity.class);
                startActivity(intent);
            }
        });

        btnRedes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                iniciarJuego("Redes");
            }
        });

        btnCiberseguridad.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                iniciarJuego("Ciberseguridad");
            }
        });

        btnMicroondas.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                iniciarJuego("Microondas");
            }
        });
    }

    private void cargarDatosJugador() {
        SharedPreferences prefs = getSharedPreferences("TeleQuizPrefs", MODE_PRIVATE);
        String nombreJugador = prefs.getString("nombreJugador", "Jugador");
        tvNombreJugador.setText("Bienvenido, " + nombreJugador);
    }

    private void iniciarJuego(String tematica) {
        Intent intent = new Intent(SeleccionTematicaActivity.this, JuegoActivity.class);
        intent.putExtra("tematica", tematica);
        startActivity(intent);
    }
}