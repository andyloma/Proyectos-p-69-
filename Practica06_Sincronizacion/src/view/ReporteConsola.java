package view;

import model.Curso;
import model.EstadoEstudiante;

public class ReporteConsola {

    public String generarTextoDocente(Curso curso, int numDocente) {
        int docenteValido = Math.max(1, Math.min(Curso.NUM_DOCENTES, numDocente));
        double[][] notas = curso.copiaNotas();
        double[] promedios = curso.getPromedios100();
        EstadoEstudiante[] estados = curso.getEstados();

        StringBuilder sb = new StringBuilder();
        sb.append("DOCENTE ").append(docenteValido).append("\n");
        sb.append(String.format("%-13s %-7s %-7s %-10s %-12s%n",
                "ESTUDIANTE", "NOTA1", "NOTA10", "PROMEDIO", "ESTADO"));

        for (int est = 0; est < Curso.NUM_ESTUDIANTES; est++) {
            sb.append(String.format("%-13s %-7.1f %-7.1f %-10.1f %-12s%n",
                    "estudiante" + (est + 1),
                    notas[est][0],
                    notas[est][Curso.NUM_NOTAS - 1],
                    promedios[est],
                    estados[est]));
        }

        sb.append(String.format("Promedio total: %.1f/100%n", curso.getPromedioGeneral100()));
        sb.append(String.format("%% de Aprobados: %.1f%%%n", curso.getPorcentajeAprobados()));
        sb.append(String.format("%% de Suspensos: %.1f%%%n", curso.getPorcentajeSuspensos()));
        sb.append(String.format("%% de Reprobados: %.1f%%%n", curso.getPorcentajeReprobados()));
        return sb.toString();
    }

    public String generarTextoTodosLosDocentes(Curso curso) {
        StringBuilder sb = new StringBuilder();
        for (int doc = 1; doc <= Curso.NUM_DOCENTES; doc++) {
            sb.append(generarTextoDocente(curso, doc));
            if (doc < Curso.NUM_DOCENTES) {
                sb.append("**************************************************\n");
            }
        }
        return sb.toString();
    }
}