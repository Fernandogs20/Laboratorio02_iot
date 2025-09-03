package com.example.telequiz;


import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class Pregunta {
    private String texto;
    private String[] opciones;
    private int respuestaCorrecta;

    public Pregunta(String texto, String[] opciones, int respuestaCorrecta) {
        this.texto = texto;
        this.opciones = opciones.clone();
        this.respuestaCorrecta = respuestaCorrecta;
    }

    public void mezclarOpciones() {
        String respuestaCorrectaTexto = opciones[respuestaCorrecta];
        List<String> listaOpciones = Arrays.asList(opciones);
        Collections.shuffle(listaOpciones);
        opciones = listaOpciones.toArray(new String[0]);

        // Encontrar la nueva posición de la respuesta correcta
        for (int i = 0; i < opciones.length; i++) {
            if (opciones[i].equals(respuestaCorrectaTexto)) {
                respuestaCorrecta = i;
                break;
            }
        }
    }

    public String getTexto() {
        return texto;
    }

    public String[] getOpciones() {
        return opciones;
    }

    public int getRespuestaCorrecta() {
        return respuestaCorrecta;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public void setOpciones(String[] opciones) {
        this.opciones = opciones;
    }

    public void setRespuestaCorrecta(int respuestaCorrecta) {
        this.respuestaCorrecta = respuestaCorrecta;
    }
}