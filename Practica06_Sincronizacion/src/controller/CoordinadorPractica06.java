package controller;

import model.Curso;

public class CoordinadorPractica06 {

    public interface ListenerEtapa {
        void onEtapa(String mensaje);
    }

    public Curso ejecutar(ListenerEtapa listener) throws InterruptedException {
        Curso curso = new Curso();

        if (listener != null) {
            listener.onEtapa("Etapa 1/3: 5 docentes registrando notas (start)...");
        }

        Thread[] hilosDocentes = new Thread[Curso.NUM_DOCENTES];
        for (int i = 0; i < Curso.NUM_DOCENTES; i++) {
            hilosDocentes[i] = new Thread(new Docente(i + 1, curso), "Docente-" + (i + 1));
            hilosDocentes[i].start();
        }

        for (Thread hilo : hilosDocentes) {
            hilo.join();
        }

        if (listener != null) {
            listener.onEtapa("Etapa 2/3: Calculando promedios y estados (join -> start)...");
        }

        Thread hiloCalculo = new Thread(new CalculoEstadisticas(curso), "Calculo-Estadisticas");
        hiloCalculo.start();
        hiloCalculo.join();

        if (listener != null) {
            listener.onEtapa("Etapa 3/3: Listo para mostrar reporte.");
        }

        return curso;
    }
}