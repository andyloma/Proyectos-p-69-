package view;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import model.Curso;
import model.EstadoEstudiante;

public class VentanaPractica06 extends JFrame {

    private static final long serialVersionUID = 1L;

    public final JButton btnEjecutar = new JButton("Ejecutar Simulación");
    public final JButton btnLimpiar = new JButton("Limpiar");
    public final JComboBox<String> cmbDocente = new JComboBox<String>(
            new String[] { "DOCENTE 1", "DOCENTE 2", "DOCENTE 3", "DOCENTE 4", "DOCENTE 5" });
    public final JLabel lblEstado = new JLabel("Estado: Listo");

    private final JLabel lblPromedio = new JLabel("Promedio: -");
    private final JLabel lblAprobados = new JLabel("Aprobados: -");
    private final JLabel lblSuspensos = new JLabel("Suspensos: -");
    private final JLabel lblReprobados = new JLabel("Reprobados: -");

    private final DefaultTableModel modeloTabla = new DefaultTableModel(
            new Object[] { "Estudiante", "Nota 1", "Nota 10", "Promedio (/100)", "Estado" }, 0);
    private final JTable tabla = new JTable(modeloTabla);
    private final JTextArea areaTexto = new JTextArea();

    public VentanaPractica06() {
        setTitle("Práctica 06 - Sincronización de Hilos (GUI)");
        setSize(760, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        JPanel panelSuperior = new JPanel(new BorderLayout(6, 6));
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));

        JPanel controles = new JPanel();
        controles.add(btnEjecutar);
        controles.add(btnLimpiar);
        controles.add(new JLabel("Vista:"));
        controles.add(cmbDocente);

        panelSuperior.add(controles, BorderLayout.WEST);
        panelSuperior.add(lblEstado, BorderLayout.EAST);
        add(panelSuperior, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Tabla", new JScrollPane(tabla));

        areaTexto.setEditable(false);
        areaTexto.setFont(new Font("Monospaced", Font.PLAIN, 12));
        tabs.addTab("Salida tipo consola", new JScrollPane(areaTexto));
        add(tabs, BorderLayout.CENTER);

        JPanel resumen = new JPanel(new GridLayout(1, 4, 8, 0));
        resumen.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));
        resumen.add(lblPromedio);
        resumen.add(lblAprobados);
        resumen.add(lblSuspensos);
        resumen.add(lblReprobados);
        add(resumen, BorderLayout.SOUTH);
    }

    public void setEstadoControles(boolean habilitado) {
        btnEjecutar.setEnabled(habilitado);
        btnLimpiar.setEnabled(habilitado);
        cmbDocente.setEnabled(habilitado);
    }

    public void mostrarCurso(Curso curso, int indiceDocente, String textoReporte) {
        double[][] notas = curso.copiaNotas();
        double[] promedios = curso.getPromedios100();
        EstadoEstudiante[] estados = curso.getEstados();

        modeloTabla.setRowCount(0);
        for (int i = 0; i < Curso.NUM_ESTUDIANTES; i++) {
            modeloTabla.addRow(new Object[] {
                    "estudiante" + (i + 1),
                    String.format("%.1f", notas[i][0]),
                    String.format("%.1f", notas[i][Curso.NUM_NOTAS - 1]),
                    String.format("%.1f", promedios[i]),
                    estados[i].name()
            });
        }

        areaTexto.setText(textoReporte);
        areaTexto.setCaretPosition(0);

        lblPromedio.setText(String.format("Promedio: %.1f/100", curso.getPromedioGeneral100()));
        lblAprobados.setText(String.format("Aprobados: %.1f%%", curso.getPorcentajeAprobados()));
        lblSuspensos.setText(String.format("Suspensos: %.1f%%", curso.getPorcentajeSuspensos()));
        lblReprobados.setText(String.format("Reprobados: %.1f%%", curso.getPorcentajeReprobados()));
        cmbDocente.setSelectedIndex(indiceDocente);
    }

    public void limpiarVista() {
        modeloTabla.setRowCount(0);
        areaTexto.setText("");
        lblPromedio.setText("Promedio: -");
        lblAprobados.setText("Aprobados: -");
        lblSuspensos.setText("Suspensos: -");
        lblReprobados.setText("Reprobados: -");
        lblEstado.setText("Estado: Limpio");
    }
}