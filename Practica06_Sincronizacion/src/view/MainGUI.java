package view;

import java.awt.EventQueue;
import controller.ControladorGUI;

public class MainGUI {

    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                VentanaPractica06 ventana = new VentanaPractica06();
                new ControladorGUI(ventana);
                ventana.setVisible(true);
            }
        });
    }
}