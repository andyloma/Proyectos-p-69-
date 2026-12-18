package controller;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.SwingUtilities;
import model.Curso;
import view.ReporteConsola;
import view.VentanaPractica06;

public class ControladorGUI implements ActionListener {

    private final VentanaPractica06 vista;
    private final CoordinadorPractica06 coordinador = new CoordinadorPractica06();
    private final ReporteConsola formateador = new ReporteConsola();
    private Curso ultimoCurso;
    private volatile boolean ejecutando = false;

    public ControladorGUI(VentanaPractica06 vista) {
        this.vista = vista;
        this.vista.btnEjecutar.addActionListener(this);
        this.vista.btnLimpiar.addActionListener(this);
        this.vista.cmbDocente.addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();
        if (src == vista.btnEjecutar && !ejecutando) {
            iniciarSimulacion();
        } else if (src == vista.btnLimpiar && !ejecutando) {
            vista.limpiarVista();
            ultimoCurso = null;
        } else if (src == vista.cmbDocente && ultimoCurso != null) {
            int idxDocente = vista.cmbDocente.getSelectedIndex();
            vista.mostrarCurso(ultimoCurso, idxDocente, formateador.generarTextoDocente(ultimoCurso, idxDocente + 1));
        }
    }

    private void iniciarSimulacion() {
        ejecutando = true;
        vista.setEstadoControles(false);
        vista.lblEstado.setText("Estado: Iniciando hilos...");

        final int docenteSeleccionado = vista.cmbDocente.getSelectedIndex() + 1;

        Thread worker = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    final Curso curso = coordinador.ejecutar(new CoordinadorPractica06.ListenerEtapa() {
                        @Override
                        public void onEtapa(final String mensaje) {
                            SwingUtilities.invokeLater(new Runnable() {
                                @Override
                                public void run() {
                                    vista.lblEstado.setText("Estado: " + mensaje);
                                }
                            });
                        }
                    });

                    ultimoCurso = curso;
                    final String textoReporte = formateador.generarTextoDocente(curso, docenteSeleccionado);

                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            vista.mostrarCurso(curso, docenteSeleccionado - 1, textoReporte);
                            vista.lblEstado.setText("Estado: Simulación completada");
                            vista.setEstadoControles(true);
                            ejecutando = false;
                        }
                    });
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            vista.lblEstado.setText("Estado: Interrumpido");
                            vista.setEstadoControles(true);
                            ejecutando = false;
                        }
                    });
                }
            }
        }, "GUI-Coordinador");

        worker.setDaemon(true);
        worker.start();
    }
}