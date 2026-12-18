package controller;

import model.Curso;

public class CalculoEstadisticas implements Runnable {

    private final Curso curso;

    public CalculoEstadisticas(Curso curso) {
        this.curso = curso;
    }

    @Override
    public void run() {
        curso.calcularPromediosYEstados();
    }
}