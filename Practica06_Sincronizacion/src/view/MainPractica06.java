package view;

import controller.CoordinadorPractica06;

public class MainPractica06 {

    public static void main(String[] args) {
        CoordinadorPractica06 coordinador = new CoordinadorPractica06();
        try {
            coordinador.ejecutar();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Ejecución interrumpida: " + e.getMessage());
        }
    }
}