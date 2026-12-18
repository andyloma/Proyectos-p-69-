package controller;

import model.Curso;
import view.ReporteConsola;

public class CoordinadorPractica06 {

    public void ejecutar() throws InterruptedException {
        Curso curso = new Curso();

        
        Thread[] hilosDocentes = new Thread[Curso.NUM_DOCENTES];
        for (int i = 0; i < Curso.NUM_DOCENTES; i++) {
            hilosDocentes[i] = new Thread(new Docente(i + 1, curso), "Docente-" + (i + 1));
            hilosDocentes[i].start();
        }

        
        for (Thread hilo : hilosDocentes) {
            hilo.join();
        }

        
        Thread hiloCalculo = new Thread(new CalculoEstadisticas(curso), "Calculo-Estadisticas");
        hiloCalculo.start();
        hiloCalculo.join();
        ReporteConsola reporte = new ReporteConsola();
        reporte.imprimirTodo(curso);
    }
}