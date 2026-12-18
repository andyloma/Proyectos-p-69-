package model;

import java.util.Random;

public class Curso {

    public static final int NUM_ESTUDIANTES = 30;
    public static final int NUM_NOTAS = 10;
    public static final int NUM_DOCENTES = 5;

    private final double[][] notas = new double[NUM_ESTUDIANTES][NUM_NOTAS];
    private final double[] promedios100 = new double[NUM_ESTUDIANTES];
    private final EstadoEstudiante[] estados = new EstadoEstudiante[NUM_ESTUDIANTES];

    private int aprobados;
    private int suspensos;
    private int reprobados;
    private double promedioGeneral100;

    public synchronized void registrarNota(int docenteIdx, int estudianteIdx, int notaIdx, double valor) {
        double notaFinal = valor;
        if (notaFinal <= 2.0) {
            Random rnd = new Random();
            notaFinal = 3.0 + rnd.nextDouble() * 7.0; 
        }
        notas[estudianteIdx][notaIdx] = redondear(notaFinal, 1);
    }

    public synchronized void calcularPromediosYEstados() {
        double sumaGeneral = 0.0;
        aprobados = 0;
        suspensos = 0;
        reprobados = 0;

        for (int i = 0; i < NUM_ESTUDIANTES; i++) {
            double suma = 0.0;
            for (int j = 0; j < NUM_NOTAS; j++) {
                suma += notas[i][j];
            }
            double prom10 = suma / NUM_NOTAS;
            double prom100 = redondear(prom10 * 10.0, 1);
            promedios100[i] = prom100;
            sumaGeneral += prom100;

            if (prom100 >= 70.0) {
                estados[i] = EstadoEstudiante.APROBADO;
                aprobados++;
            } else if (prom100 >= 65.0) {
                estados[i] = EstadoEstudiante.SUSPENSO;
                suspensos++;
            } else {
                estados[i] = EstadoEstudiante.REPROBADO;
                reprobados++;
            }
        }
        promedioGeneral100 = redondear(sumaGeneral / NUM_ESTUDIANTES, 1);
    }

    public synchronized double[][] copiaNotas() {
        double[][] copia = new double[NUM_ESTUDIANTES][NUM_NOTAS];
        for (int i = 0; i < NUM_ESTUDIANTES; i++) {
            System.arraycopy(notas[i], 0, copia[i], 0, NUM_NOTAS);
        }
        return copia;
    }

    public synchronized double[] getPromedios100() {
        return promedios100.clone();
    }

    public synchronized EstadoEstudiante[] getEstados() {
        return estados.clone();
    }

    public synchronized double getPromedioGeneral100() {
        return promedioGeneral100;
    }

    public synchronized double getPorcentajeAprobados() {
        return redondear((aprobados * 100.0) / NUM_ESTUDIANTES, 1);
    }

    public synchronized double getPorcentajeSuspensos() {
        return redondear((suspensos * 100.0) / NUM_ESTUDIANTES, 1);
    }

    public synchronized double getPorcentajeReprobados() {
        return redondear((reprobados * 100.0) / NUM_ESTUDIANTES, 1);
    }

    private double redondear(double valor, int decimales) {
        double factor = Math.pow(10, decimales);
        return Math.round(valor * factor) / factor;
    }
}