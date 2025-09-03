package com.example.telequiz;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.*;

public class JuegoActivity extends AppCompatActivity {
    private TextView tvNombreApp, tvTematica, tvPregunta, tvPuntaje, tvNumeroPregunta;
    private Button btnVolver, btnPerfil, btnPistas, btnAnterior, btnSiguiente;
    private Button btnOpcion1, btnOpcion2, btnOpcion3, btnOpcion4;

    private String tematica;
    private List<Pregunta> preguntas;
    private int preguntaActual = 0;
    private int puntajeTotal = 0;
    private int pistasUsadas = 0;
    private boolean[] preguntasRespondidas = new boolean[7];
    private boolean[] respuestasCorrectas = new boolean[7];
    private int[] puntajesPorPregunta = new int[7];
    private int[] pistasUsadasPorPregunta = new int[7];
    private int rachaConsecutiva = 0;
    private boolean ultimaRespuestaCorrecta = false;
    private long tiempoInicio;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_juego);

        tiempoInicio = System.currentTimeMillis();
        tematica = getIntent().getStringExtra("tematica");

        inicializarVistas();
        configurarListeners();
        generarPreguntas();
        mostrarPregunta();
    }

    private void inicializarVistas() {
        tvNombreApp = findViewById(R.id.tvNombreApp);
        tvTematica = findViewById(R.id.tvTematica);
        tvPregunta = findViewById(R.id.tvPregunta);
        tvPuntaje = findViewById(R.id.tvPuntaje);
        tvNumeroPregunta = findViewById(R.id.tvNumeroPregunta);

        btnVolver = findViewById(R.id.btnVolver);
        btnPerfil = findViewById(R.id.btnPerfil);
        btnPistas = findViewById(R.id.btnPistas);
        btnAnterior = findViewById(R.id.btnAnterior);
        btnSiguiente = findViewById(R.id.btnSiguiente);

        btnOpcion1 = findViewById(R.id.btnOpcion1);
        btnOpcion2 = findViewById(R.id.btnOpcion2);
        btnOpcion3 = findViewById(R.id.btnOpcion3);
        btnOpcion4 = findViewById(R.id.btnOpcion4);

        tvTematica.setText("Temática: " + tematica);
        actualizarPuntaje();
    }

    private void configurarListeners() {
        btnVolver.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Guardar partida cancelada
                guardarPartidaCancelada();
                finish();
            }
        });

        btnPerfil.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(JuegoActivity.this, PerfilEstadisticasActivity.class);
                intent.putExtra("partidaEnCurso", true);
                startActivity(intent);
            }
        });

        btnPistas.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                usarPista();
            }
        });

        btnAnterior.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (preguntaActual > 0) {
                    preguntaActual--;
                    mostrarPregunta();
                }
            }
        });

        btnSiguiente.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (preguntaActual < 6 && preguntasRespondidas[preguntaActual + 1]) {
                    preguntaActual++;
                    mostrarPregunta();
                }
            }
        });

        configurarListenersOpciones();
    }

    private void configurarListenersOpciones() {
        View.OnClickListener opcionListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!preguntasRespondidas[preguntaActual]) {
                    responderPregunta((Button) v);
                }
            }
        };

        btnOpcion1.setOnClickListener(opcionListener);
        btnOpcion2.setOnClickListener(opcionListener);
        btnOpcion3.setOnClickListener(opcionListener);
        btnOpcion4.setOnClickListener(opcionListener);
    }

    private void generarPreguntas() {
        preguntas = new ArrayList<>();

        if (tematica.equals("Redes")) {
            generarPreguntasRedes();
        } else if (tematica.equals("Ciberseguridad")) {
            generarPreguntasCiberseguridad();
        } else if (tematica.equals("Microondas")) {
            generarPreguntasMicroondas();
        }

        // Mezclar preguntas aleatoriamente
        Collections.shuffle(preguntas);

        // Solo tomar las primeras 7 preguntas
        preguntas = preguntas.subList(0, 7);

        // Mezclar opciones de cada pregunta
        for (Pregunta pregunta : preguntas) {
            pregunta.mezclarOpciones();
        }
    }

    private void generarPreguntasRedes() {
        preguntas.add(new Pregunta("¿Qué significa TCP?",
                new String[]{"Transmission Control Protocol", "Transfer Control Protocol", "Transport Control Packet", "Transmission Connection Protocol"}, 0));
        preguntas.add(new Pregunta("¿Cuál es el puerto por defecto de HTTP?",
                new String[]{"80", "443", "21", "25"}, 0));
        preguntas.add(new Pregunta("¿Qué significa IP?",
                new String[]{"Internet Protocol", "Internal Protocol", "Internet Package", "Internal Package"}, 0));
        preguntas.add(new Pregunta("¿Cuál es la dirección IP de loopback?",
                new String[]{"127.0.0.1", "192.168.1.1", "10.0.0.1", "172.16.0.1"}, 0));
        preguntas.add(new Pregunta("¿Qué capa del modelo OSI maneja el enrutamiento?",
                new String[]{"Capa 3 - Red", "Capa 2 - Enlace", "Capa 4 - Transporte", "Capa 1 - Física"}, 0));
        preguntas.add(new Pregunta("¿Qué protocolo se usa para transferir archivos?",
                new String[]{"FTP", "HTTP", "SMTP", "DNS"}, 0));
        preguntas.add(new Pregunta("¿Cuántos bits tiene una dirección IPv4?",
                new String[]{"32", "64", "128", "16"}, 0));
        preguntas.add(new Pregunta("¿Qué significa DNS?",
                new String[]{"Domain Name System", "Dynamic Name System", "Domain Network Service", "Data Name System"}, 0));
    }

    private void generarPreguntasCiberseguridad() {
        preguntas.add(new Pregunta("¿Qué es un firewall?",
                new String[]{"Sistema de seguridad de red", "Virus informático", "Programa antivirus", "Servidor web"}, 0));
        preguntas.add(new Pregunta("¿Qué significa DDoS?",
                new String[]{"Distributed Denial of Service", "Direct Denial of Service", "Dynamic Denial of Service", "Distributed Data of Service"}, 0));
        preguntas.add(new Pregunta("¿Qué es phishing?",
                new String[]{"Técnica de ingeniería social", "Tipo de malware", "Protocolo de seguridad", "Sistema operativo"}, 0));
        preguntas.add(new Pregunta("¿Qué puerto usa HTTPS?",
                new String[]{"443", "80", "21", "25"}, 0));
        preguntas.add(new Pregunta("¿Qué es un rootkit?",
                new String[]{"Malware que oculta su presencia", "Sistema de autenticación", "Protocolo de encriptación", "Herramienta de backup"}, 0));
        preguntas.add(new Pregunta("¿Qué significa VPN?",
                new String[]{"Virtual Private Network", "Virtual Public Network", "Variable Private Network", "Virtual Protocol Network"}, 0));
        preguntas.add(new Pregunta("¿Qué es la criptografía?",
                new String[]{"Técnica para proteger información", "Tipo de virus", "Protocolo de red", "Sistema operativo"}, 0));
        preguntas.add(new Pregunta("¿Qué es un exploit?",
                new String[]{"Código que aprovecha vulnerabilidades", "Antivirus", "Sistema de backup", "Protocolo seguro"}, 0));
    }

    private void generarPreguntasMicroondas() {
        preguntas.add(new Pregunta("¿Qué frecuencia utilizan los hornos microondas?",
                new String[]{"2.45 GHz", "5 GHz", "1 GHz", "10 GHz"}, 0));
        preguntas.add(new Pregunta("¿Quién inventó el horno microondas?",
                new String[]{"Percy Spencer", "James Watt", "Thomas Edison", "Nikola Tesla"}, 0));
        preguntas.add(new Pregunta("¿En qué año se inventó el microondas?",
                new String[]{"1945", "1950", "1960", "1935"}, 0));
        preguntas.add(new Pregunta("¿Qué material NO debe usarse en microondas?",
                new String[]{"Metal", "Vidrio", "Cerámica", "Plástico apto"}, 0));
        preguntas.add(new Pregunta("¿Cómo calientan los alimentos las microondas?",
                new String[]{"Agitando las moléculas de agua", "Por radiación infrarroja", "Por conducción térmica", "Por convección"}, 0));
        preguntas.add(new Pregunta("¿Qué significa la potencia en watts de un microondas?",
                new String[]{"Velocidad de calentamiento", "Tamaño del horno", "Consumo eléctrico", "Temperatura máxima"}, 0));
        preguntas.add(new Pregunta("¿Por qué gira el plato en el microondas?",
                new String[]{"Para calentar uniformemente", "Por decoración", "Para hacer ruido", "Para ahorrar energía"}, 0));
        preguntas.add(new Pregunta("¿Qué es el magnetrón en un microondas?",
                new String[]{"Generador de microondas", "Plato giratorio", "Sistema de ventilación", "Temporizador"}, 0));
    }

    private void mostrarPregunta() {
        Pregunta pregunta = preguntas.get(preguntaActual);

        tvNumeroPregunta.setText("Pregunta " + (preguntaActual + 1) + " de 7");
        tvPregunta.setText(pregunta.getTexto());

        String[] opciones = pregunta.getOpciones();
        btnOpcion1.setText("A) " + opciones[0]);
        btnOpcion2.setText("B) " + opciones[1]);
        btnOpcion3.setText("C) " + opciones[2]);
        btnOpcion4.setText("D) " + opciones[3]);

        // Resetear colores de botones
        resetearColoresBotones();

        // Si la pregunta ya fue respondida, mostrar el resultado
        if (preguntasRespondidas[preguntaActual]) {
            mostrarResultadoPregunta();
        }

        // Configurar navegación
        btnAnterior.setEnabled(preguntaActual > 0);
        btnSiguiente.setEnabled(preguntaActual < 6 && preguntasRespondidas[preguntaActual + 1]);

        // Configurar pistas
        btnPistas.setEnabled(pistasUsadas < 3 && pistasUsadasPorPregunta[preguntaActual] == 0 && !preguntasRespondidas[preguntaActual]);
        btnPistas.setText("Pistas (" + (3 - pistasUsadas) + ")");

        actualizarPuntaje();
    }

    private void resetearColoresBotones() {
        btnOpcion1.setBackgroundColor(Color.parseColor("#E0E0E0"));
        btnOpcion2.setBackgroundColor(Color.parseColor("#E0E0E0"));
        btnOpcion3.setBackgroundColor(Color.parseColor("#E0E0E0"));
        btnOpcion4.setBackgroundColor(Color.parseColor("#E0E0E0"));
    }

    private void mostrarResultadoPregunta() {
        Pregunta pregunta = preguntas.get(preguntaActual);
        int respuestaCorrecta = pregunta.getRespuestaCorrecta();

        Button[] botones = {btnOpcion1, btnOpcion2, btnOpcion3, btnOpcion4};

        // Mostrar respuesta correcta en verde
        botones[respuestaCorrecta].setBackgroundColor(Color.parseColor("#4CAF50"));

        // Si la respuesta fue incorrecta, mostrar en rojo
        if (!respuestasCorrectas[preguntaActual]) {
            // Encontrar qué botón presionó el usuario (esto se guarda cuando responde)
            // Por simplicidad, asumimos que se guarda en algún lugar
        }

        // Mostrar puntaje obtenido en esta pregunta
        tvPregunta.setText(pregunta.getTexto() + "\n\nPuntaje obtenido: " + puntajesPorPregunta[preguntaActual]);
    }

    private void responderPregunta(Button botonPresionado) {
        Pregunta pregunta = preguntas.get(preguntaActual);
        int respuestaSeleccionada = -1;

        if (botonPresionado == btnOpcion1) respuestaSeleccionada = 0;
        else if (botonPresionado == btnOpcion2) respuestaSeleccionada = 1;
        else if (botonPresionado == btnOpcion3) respuestaSeleccionada = 2;
        else if (botonPresionado == btnOpcion4) respuestaSeleccionada = 3;

        boolean esCorrecta = respuestaSeleccionada == pregunta.getRespuestaCorrecta();

        // Calcular puntaje
        int puntajePregunta = calcularPuntajePregunta(esCorrecta);

        // Guardar datos de la respuesta
        preguntasRespondidas[preguntaActual] = true;
        respuestasCorrectas[preguntaActual] = esCorrecta;
        puntajesPorPregunta[preguntaActual] = puntajePregunta;
        puntajeTotal += puntajePregunta;

        // Mostrar resultado visual
        Button[] botones = {btnOpcion1, btnOpcion2, btnOpcion3, btnOpcion4};
        botones[pregunta.getRespuestaCorrecta()].setBackgroundColor(Color.parseColor("#4CAF50"));

        if (!esCorrecta) {
            botonPresionado.setBackgroundColor(Color.parseColor("#F44336"));
        }

        // Verificar si terminó el juego
        if (todasPreguntasRespondidas()) {
            terminarJuego();
        } else {
            // Avanzar a la siguiente pregunta si existe
            if (preguntaActual < 6) {
                new android.os.Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        preguntaActual++;
                        mostrarPregunta();
                    }
                }, 1500);
            }
        }

        actualizarPuntaje();
    }

    private int calcularPuntajePregunta(boolean esCorrecta) {
        int puntajeBase = esCorrecta ? 2 : -3;
        int multiplicador = 1;

        if (esCorrecta && ultimaRespuestaCorrecta) {
            rachaConsecutiva++;
            multiplicador = (int) Math.pow(2, rachaConsecutiva);
        } else if (!esCorrecta && !ultimaRespuestaCorrecta && preguntaActual > 0) {
            rachaConsecutiva++;
            multiplicador = (int) Math.pow(2, rachaConsecutiva);
        } else {
            rachaConsecutiva = 0;
        }

        ultimaRespuestaCorrecta = esCorrecta;

        return puntajeBase * multiplicador;
    }

    private void usarPista() {
        if (pistasUsadas >= 3 || pistasUsadasPorPregunta[preguntaActual] > 0 || preguntasRespondidas[preguntaActual]) {
            return;
        }

        Pregunta pregunta = preguntas.get(preguntaActual);
        Button[] botones = {btnOpcion1, btnOpcion2, btnOpcion3, btnOpcion4};

        // Encontrar una opción incorrecta para descartar
        List<Integer> opcionesIncorrectas = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            if (i != pregunta.getRespuestaCorrecta()) {
                opcionesIncorrectas.add(i);
            }
        }

        // Descartar una opción incorrecta aleatoriamente
        Collections.shuffle(opcionesIncorrectas);
        int opcionADescartar = opcionesIncorrectas.get(0);

        botones[opcionADescartar].setBackgroundColor(Color.parseColor("#BDBDBD"));
        botones[opcionADescartar].setEnabled(false);

        pistasUsadas++;
        pistasUsadasPorPregunta[preguntaActual] = 1;

        btnPistas.setText("Pistas (" + (3 - pistasUsadas) + ")");
        btnPistas.setEnabled(false);

        Toast.makeText(this, "Pista usada: Se ha descartado una opción incorrecta", Toast.LENGTH_SHORT).show();
    }

    private boolean todasPreguntasRespondidas() {
        for (boolean respondida : preguntasRespondidas) {
            if (!respondida) return false;
        }
        return true;
    }

    private void terminarJuego() {
        long tiempoFin = System.currentTimeMillis();
        long duracionMs = tiempoFin - tiempoInicio;
        int duracionSegundos = (int) (duracionMs / 1000);

        // Guardar resultado de la partida
        guardarResultadoPartida(duracionSegundos, false);

        // Mostrar pantalla de resultados
        Intent intent = new Intent(JuegoActivity.this, ResultadosActivity.class);
        intent.putExtra("puntajeTotal", puntajeTotal);
        intent.putExtra("duracion", duracionSegundos);
        intent.putExtra("tematica", tematica);
        startActivity(intent);
        finish();
    }

    private void guardarPartidaCancelada() {
        long tiempoFin = System.currentTimeMillis();
        long duracionMs = tiempoFin - tiempoInicio;
        int duracionSegundos = (int) (duracionMs / 1000);

        guardarResultadoPartida(duracionSegundos, true);
    }

    private void guardarResultadoPartida(int duracion, boolean cancelada) {
        SharedPreferences prefs = getSharedPreferences("TeleQuizPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        // Incrementar contador de partidas
        int partidasJugadas = prefs.getInt("partidasJugadas", 0) + 1;
        editor.putInt("partidasJugadas", partidasJugadas);

        // Guardar historial
        String fecha = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
        String resultado = cancelada ? "Canceló" : String.valueOf(puntajeTotal);
        String entrada = fecha + "|" + tematica + "|" + resultado + "|" + duracion;

        Set<String> historial = prefs.getStringSet("historialPartidas", new HashSet<String>());
        historial = new HashSet<>(historial); // Crear copia mutable
        historial.add(entrada);
        editor.putStringSet("historialPartidas", historial);

        editor.apply();
    }

    private void actualizarPuntaje() {
        tvPuntaje.setText("Puntaje: " + puntajeTotal);

        // Cambiar color según puntaje
        if (puntajeTotal >= 0) {
            tvPuntaje.setTextColor(Color.parseColor("#4CAF50"));
        } else {
            tvPuntaje.setTextColor(Color.parseColor("#F44336"));
        }
    }
}