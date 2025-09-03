package com.example.telequiz;


import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.*;

public class PerfilEstadisticasActivity extends AppCompatActivity {
    private TextView tvNombreJugador, tvFechaInicio, tvPartidasJugadas, tvTituloHistorial;
    private LinearLayout layoutHistorial;
    private Button btnVolver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perfil_estadisticas);

        inicializarVistas();
        cargarDatosUsuario();
        cargarHistorialPartidas();
        configurarListeners();
    }

    private void inicializarVistas() {
        tvNombreJugador = findViewById(R.id.tvNombreJugador);
        tvFechaInicio = findViewById(R.id.tvFechaInicio);
        tvPartidasJugadas = findViewById(R.id.tvPartidasJugadas);
        tvTituloHistorial = findViewById(R.id.tvTituloHistorial);
        layoutHistorial = findViewById(R.id.layoutHistorial);
        btnVolver = findViewById(R.id.btnVolver);
    }

    private void cargarDatosUsuario() {
        SharedPreferences prefs = getSharedPreferences("TeleQuizPrefs", MODE_PRIVATE);

        String nombreJugador = prefs.getString("nombreJugador", "Jugador");
        String fechaInicio = prefs.getString("fechaInicioJuego", "No registrada");
        int partidasJugadas = prefs.getInt("partidasJugadas", 0);

        tvNombreJugador.setText("Jugador: " + nombreJugador);
        tvFechaInicio.setText("Fecha de inicio: " + fechaInicio);
        tvPartidasJugadas.setText("Partidas jugadas: " + partidasJugadas);
    }

    private void cargarHistorialPartidas() {
        SharedPreferences prefs = getSharedPreferences("TeleQuizPrefs", MODE_PRIVATE);
        Set<String> historialSet = prefs.getStringSet("historialPartidas", new HashSet<String>());

        // Verificar si hay una partida en curso
        boolean partidaEnCurso = getIntent().getBooleanExtra("partidaEnCurso", false);

        // Convertir a lista para poder ordenar
        List<EntradaHistorial> historial = new ArrayList<>();

        for (String entrada : historialSet) {
            String[] partes = entrada.split("\\|");
            if (partes.length == 4) {
                historial.add(new EntradaHistorial(partes[0], partes[1], partes[2], partes[3]));
            }
        }

        // Si hay una partida en curso, agregarla
        if (partidaEnCurso) {
            String fechaActual = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
            historial.add(new EntradaHistorial(fechaActual, "En curso", "En curso", "0"));
        }

        // Ordenar por fecha (más reciente primero)
        Collections.sort(historial, new Comparator<EntradaHistorial>() {
            @Override
            public int compare(EntradaHistorial a, EntradaHistorial b) {
                return b.fecha.compareTo(a.fecha);
            }
        });

        // Mostrar historial
        layoutHistorial.removeAllViews();

        if (historial.isEmpty()) {
            TextView tvSinHistorial = new TextView(this);
            tvSinHistorial.setText("No hay partidas registradas");
            tvSinHistorial.setTextSize(16);
            tvSinHistorial.setPadding(16, 16, 16, 16);
            layoutHistorial.addView(tvSinHistorial);
        } else {
            for (EntradaHistorial entrada : historial) {
                View vistaEntrada = crearVistaEntrada(entrada);
                layoutHistorial.addView(vistaEntrada);
            }
        }
    }

    private View crearVistaEntrada(EntradaHistorial entrada) {
        LinearLayout layoutEntrada = new LinearLayout(this);
        layoutEntrada.setOrientation(LinearLayout.VERTICAL);
        layoutEntrada.setPadding(16, 16, 16, 16);
        layoutEntrada.setBackgroundResource(android.R.drawable.dialog_holo_light_frame);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 8, 0, 8);
        layoutEntrada.setLayoutParams(params);

        // Primera línea: Fecha y temática
        TextView tvFechaTematica = new TextView(this);
        tvFechaTematica.setText(entrada.fecha + " - " + entrada.tematica);
        tvFechaTematica.setTextSize(14);
        tvFechaTematica.setTextColor(Color.BLACK);
        layoutEntrada.addView(tvFechaTematica);

        // Segunda línea: Resultado
        TextView tvResultado = new TextView(this);
        if (entrada.resultado.equals("En curso")) {
            tvResultado.setText("Partida en curso");
            tvResultado.setTextColor(Color.parseColor("#FF9800"));
            layoutEntrada.setBackgroundColor(Color.parseColor("#FFF3E0"));
        } else if (entrada.resultado.equals("Canceló")) {
            tvResultado.setText("Partida cancelada");
            tvResultado.setTextColor(Color.parseColor("#757575"));
        } else {
            int puntaje = Integer.parseInt(entrada.resultado);
            tvResultado.setText("Puntaje: " + puntaje);

            if (puntaje >= 0) {
                tvResultado.setTextColor(Color.parseColor("#4CAF50"));
                layoutEntrada.setBackgroundColor(Color.parseColor("#E8F5E8"));
            } else {
                tvResultado.setTextColor(Color.parseColor("#F44336"));
                layoutEntrada.setBackgroundColor(Color.parseColor("#FFEBEE"));
            }
        }
        tvResultado.setTextSize(16);
        tvResultado.setTypeface(null, android.graphics.Typeface.BOLD);
        layoutEntrada.addView(tvResultado);

        // Tercera línea: Tiempo (solo si no es partida cancelada o en curso)
        if (!entrada.resultado.equals("Canceló") && !entrada.resultado.equals("En curso")) {
            TextView tvTiempo = new TextView(this);
            int duracion = Integer.parseInt(entrada.duracion);
            int minutos = duracion / 60;
            int segundos = duracion % 60;
            tvTiempo.setText(String.format("Tiempo: %02d:%02d", minutos, segundos));
            tvTiempo.setTextSize(12);
            tvTiempo.setTextColor(Color.parseColor("#666666"));
            layoutEntrada.addView(tvTiempo);
        }

        return layoutEntrada;
    }

    private void configurarListeners() {
        btnVolver.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    // Clase auxiliar para manejar las entradas del historial
    private static class EntradaHistorial {
        String fecha;
        String tematica;
        String resultado;
        String duracion;

        EntradaHistorial(String fecha, String tematica, String resultado, String duracion) {
            this.fecha = fecha;
            this.tematica = tematica;
            this.resultado = resultado;
            this.duracion = duracion;
        }
    }
}