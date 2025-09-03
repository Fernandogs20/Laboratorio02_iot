package com.example.telequiz;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.telequiz.SeleccionTematicaActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private EditText etNombreJugador;
    private Button btnEntrarJuego;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etNombreJugador = findViewById(R.id.etNombreJugador);
        btnEntrarJuego = findViewById(R.id.btnEntrarJuego);

        btnEntrarJuego.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String nombreJugador = etNombreJugador.getText().toString().trim();
                if (!nombreJugador.isEmpty()) {
                    // Guardar nombre del jugador y fecha de inicio
                    SharedPreferences prefs = getSharedPreferences("TeleQuizPrefs", MODE_PRIVATE);
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.putString("nombreJugador", nombreJugador);

                    // Solo guardar la fecha de inicio del juego si es la primera vez
                    if (!prefs.contains("fechaInicioJuego")) {
                        String fechaInicio = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                                .format(new Date());
                        editor.putString("fechaInicioJuego", fechaInicio);
                    }

                    editor.apply();

                    // Ir a la selección de temáticas
                    Intent intent = new Intent(MainActivity.this, SeleccionTematicaActivity.class);
                    startActivity(intent);
                } else {
                    Toast.makeText(MainActivity.this, "Por favor ingresa tu nombre", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}