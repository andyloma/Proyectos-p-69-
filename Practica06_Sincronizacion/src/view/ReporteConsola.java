package view;

import model.Curso;
import model.EstadoEstudiante;

public class ReporteConsola {

    public void imprimirTodo(Curso curso) {
        double[][] notas = curso.copiaNotas();
        double[] promedios = curso.getPromedios100();
        EstadoEstudiante[] estados = curso.getEstados();

        for (int doc = 1; doc <= Curso.NUM_DOCENTES; doc++) {
            System.out.println("DOCENTE " + doc);
            System.out.printf("%-13s %-7s %-7s %-10s %-12s%n",
                    "ESTUDIANTE", "NOTA1", "NOTA10", "PROMEDIO", "ESTADO");

            for (int est = 0; est < Curso.NUM_ESTUDIANTES; est++) {
                System.out.printf("%-13s %-7.1f %-7.1f %-10.1f %-12s%n",
                        "estudiante" + (est + 1),
                        notas[est][0],
                        notas[est][Curso.NUM_NOTAS - 1],
                        promedios[est],
                        estados[est]);
            }

            System.out.printf("Promedio total: %.1f/100%n", curso.getPromedioGeneral100());
            System.out.printf("%% de Aprobados: %.1f%%%n", curso.getPorcentajeAprobados());
            System.out.printf("%% de Suspensos: %.1f%%%n", curso.getPorcentajeSuspensos());
            System.out.printf("%% de Reprobados: %.1f%%%n", curso.getPorcentajeReprobados());

            if (doc < Curso.NUM_DOCENTES) {
                System.out.println("**************************************************");
            }
        }
    }
}