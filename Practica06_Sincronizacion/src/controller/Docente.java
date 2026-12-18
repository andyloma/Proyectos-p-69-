package controller;

import java.util.Random;
import model.Curso;

public class Docente implements Runnable {

    private final int idDocente;
    private final Curso curso;
    private final Random random = new Random();

    public Docente(int idDocente, Curso curso) {
        this.idDocente = idDocente;
        this.curso = curso;
    }

    @Override
    public void run() {
        for (int est = 0; est < Curso.NUM_ESTUDIANTES; est++) {
            for (int n = 0; n < Curso.NUM_NOTAS; n++) {
                double nota = random.nextDouble() * 10.0; // 0.0 a 10.0
                curso.registrarNota(idDocente, est, n, nota);
            }
        }
    }
}