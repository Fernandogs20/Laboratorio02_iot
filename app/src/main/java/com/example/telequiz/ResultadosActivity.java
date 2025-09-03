package com.example.telequiz;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

public class ResultadosActivity extends AppCompatActivity {
    private TextView tvTituloResultado, tvPuntajeFinal, tvTiempo, tvMensaje;
    private Button btnVolverJugar, btnVerPerfil;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resultados);

        inicializarVistas();
        mostrarResultados();
        configurarListeners();

        // ✅ Manejo del botón/gesto "Atrás" con OnBackPressedDispatcher
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                Intent intent = new Intent(ResultadosActivity.this, SeleccionTematicaActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            }
        });
    }

    private void inicializarVistas() {
        tvTituloResultado = findViewById(R.id.tvTituloResultado);
        tvPuntajeFinal = findViewById(R.id.tvPuntajeFinal);
        tvTiempo = findViewById(R.id.tvTiempo);
        tvMensaje = findViewById(R.id.tvMensaje);
        btnVolverJugar = findViewById(R.id.btnVolverJugar);
        btnVerPerfil = findViewById(R.id.btnVerPerfil);
    }

    private void mostrarResultados() {
        int puntajeTotal = getIntent().getIntExtra("puntajeTotal", 0);
        int duracion = getIntent().getIntExtra("duracion", 0);
        String tematica = getIntent().getStringExtra("tematica");

        tvTituloResultado.setText("¡Juego Terminado!");
        tvPuntajeFinal.setText("Puntaje Final: " + puntajeTotal);

        // Convertir duración a minutos y segundos
        int minutos = duracion / 60;
        int segundos = duracion % 60;
        tvTiempo.setText(String.format("Tiempo: %02d:%02d", minutos, segundos));

        // Configurar color y mensaje según el puntaje
        if (puntajeTotal >= 0) {
            tvPuntajeFinal.setTextColor(Color.parseColor("#4CAF50"));
            tvMensaje.setText("¡Felicitaciones! Has obtenido un puntaje positivo en " + tematica);
            tvMensaje.setTextColor(Color.parseColor("#4CAF50"));
        } else {
            tvPuntajeFinal.setTextColor(Color.parseColor("#F44336"));
            tvMensaje.setText("¡No te desanimes! Puedes intentarlo de nuevo en " + tematica);
            tvMensaje.setTextColor(Color.parseColor("#F44336"));
        }
    }

    private void configurarListeners() {
        btnVolverJugar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Volver a la selección de temáticas
                Intent intent = new Intent(ResultadosActivity.this, SeleccionTematicaActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            }
        });

        btnVerPerfil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ResultadosActivity.this, PerfilEstadisticasActivity.class);
                startActivity(intent);
            }
        });
    }
}
