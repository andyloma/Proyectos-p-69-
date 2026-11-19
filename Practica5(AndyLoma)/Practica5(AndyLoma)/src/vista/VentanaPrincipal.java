package vista;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.util.ArrayList;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;

import controlador.Controlador;
import modelo.Mecanico;
import modelo.ReceptorResultado;
import modelo.ResultadoMecanico;

/**
 * Ventana principal (composición visual con WindowBuilder).
 * Tiene el botón "Iniciar revisión", el indicador "N de 10 mecánicos procesados"
 * y un panel de resultados por cada mecánico que se llena conforme su hilo termina.
 *
 * Los hilos NO tocan la interfaz: entregan su resultado y la ventana lo muestra
 * con SwingUtilities.invokeLater, que es la forma segura de actualizar Swing.
 *
 * Cubre: RF-05, RF-08, RNF-04, RNF-05 | Diseño: DIS-08
 */
public class VentanaPrincipal extends JFrame {

	private static final long serialVersionUID = 1L;

	private JPanel contentPane;
	private JButton btnIniciarRevision;
	private JLabel lblEstado;
	private JProgressBar progressRevision;
	private JPanel panelResultados;
	private PanelMecanico[] paneles;

	private final Controlador controlador = new Controlador();
	private int terminados;
	private int aprobados;

	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(new Runnable() {
			public void run() {
				try {
					UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
					VentanaPrincipal frame = new VentanaPrincipal();
					frame.setLocationRelativeTo(null);
					frame.setVisible(true);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
	}

	/**
	 * Create the frame.
	 */
	public VentanaPrincipal() {
		setTitle("Revisión Vehicular Corpaire - Manejo de Hilos");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 1120, 760);
		setMinimumSize(new Dimension(1020, 520));
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(12, 12, 12, 12));
		setContentPane(contentPane);
		contentPane.setLayout(new BorderLayout(0, 10));

		JPanel panelSuperior = new JPanel();
		contentPane.add(panelSuperior, BorderLayout.NORTH);
		panelSuperior.setLayout(new BorderLayout(15, 0));

		btnIniciarRevision = new JButton("Iniciar revisión");
		btnIniciarRevision.setFont(new Font("Dialog", Font.BOLD, 14));
		btnIniciarRevision.setPreferredSize(new Dimension(170, 46));
		btnIniciarRevision.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				iniciarRevision();
			}
		});
		panelSuperior.add(btnIniciarRevision, BorderLayout.WEST);

		JPanel panelEstado = new JPanel();
		panelSuperior.add(panelEstado, BorderLayout.CENTER);
		panelEstado.setLayout(new GridLayout(2, 1, 0, 4));

		lblEstado = new JLabel("Presione «Iniciar revisión» para consultar a los 10 mecánicos.");
		panelEstado.add(lblEstado);

		progressRevision = new JProgressBar();
		progressRevision.setMaximum(10);
		progressRevision.setStringPainted(true);
		progressRevision.setString("0 de 10 mecánicos procesados");
		panelEstado.add(progressRevision);

		JScrollPane scrollPane = new JScrollPane();
		scrollPane.getVerticalScrollBar().setUnitIncrement(24);
		contentPane.add(scrollPane, BorderLayout.CENTER);

		panelResultados = new JPanel();
		panelResultados.setBorder(new EmptyBorder(2, 2, 2, 2));
		scrollPane.setViewportView(panelResultados);
		panelResultados.setLayout(new GridLayout(5, 2, 10, 10));

		PanelMecanico panelMecanico1 = new PanelMecanico();
		panelResultados.add(panelMecanico1);

		PanelMecanico panelMecanico2 = new PanelMecanico();
		panelResultados.add(panelMecanico2);

		PanelMecanico panelMecanico3 = new PanelMecanico();
		panelResultados.add(panelMecanico3);

		PanelMecanico panelMecanico4 = new PanelMecanico();
		panelResultados.add(panelMecanico4);

		PanelMecanico panelMecanico5 = new PanelMecanico();
		panelResultados.add(panelMecanico5);

		PanelMecanico panelMecanico6 = new PanelMecanico();
		panelResultados.add(panelMecanico6);

		PanelMecanico panelMecanico7 = new PanelMecanico();
		panelResultados.add(panelMecanico7);

		PanelMecanico panelMecanico8 = new PanelMecanico();
		panelResultados.add(panelMecanico8);

		PanelMecanico panelMecanico9 = new PanelMecanico();
		panelResultados.add(panelMecanico9);

		PanelMecanico panelMecanico10 = new PanelMecanico();
		panelResultados.add(panelMecanico10);

		paneles = new PanelMecanico[] { panelMecanico1, panelMecanico2, panelMecanico3,
				panelMecanico4, panelMecanico5, panelMecanico6, panelMecanico7,
				panelMecanico8, panelMecanico9, panelMecanico10 };
	}

	// ------------------------------------------------------------------
	// Acciones de la ventana (la lógica real está en el Controlador)
	// ------------------------------------------------------------------

	/** Carga los archivos, prepara los 10 paneles y lanza los 10 hilos (RF-01, RF-02, RF-05). */
	private void iniciarRevision() {
		ArrayList<Mecanico> mecanicos;
		try {
			mecanicos = controlador.cargarMecanicos();
		} catch (IOException | IllegalStateException ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(),
					"No se pudo iniciar la revisión", JOptionPane.ERROR_MESSAGE);
			return;
		}

		btnIniciarRevision.setEnabled(false);
		terminados = 0;
		aprobados = 0;
		progressRevision.setValue(0);
		progressRevision.setString("0 de " + mecanicos.size() + " mecánicos procesados");
		lblEstado.setText("Revisión en curso: " + mecanicos.size()
				+ " hilos consultando al servidor al mismo tiempo…");

		for (int i = 0; i < paneles.length; i++) {
			Mecanico mecanico = mecanicos.get(i);
			paneles[i].iniciarEspera(mecanico.getNombre(), mecanico.getMarca());
		}

		controlador.iniciarRevision(new ReceptorResultado() {
			// Este método lo llama el hilo de cada mecánico; la pantalla se actualiza
			// en el hilo de Swing con invokeLater.
			public void recibir(final ResultadoMecanico resultado) {
				SwingUtilities.invokeLater(new Runnable() {
					public void run() {
						mostrarResultado(resultado);
					}
				});
			}
		});
	}

	/** Muestra el resultado de un mecánico en su panel apenas su hilo termina (RF-08). */
	private void mostrarResultado(ResultadoMecanico resultado) {
		int total = controlador.getMecanicos().size();
		int indice = controlador.getMecanicos().indexOf(resultado.getMecanico());

		terminados++;
		if (resultado.isAprobado()) {
			aprobados++;
		}
		paneles[indice].mostrarResultado(resultado, terminados);

		progressRevision.setValue(terminados);
		progressRevision.setString(terminados + " de " + total + " mecánicos procesados");

		if (terminados == total) {
			lblEstado.setText("Revisión terminada: " + aprobados + " lotes pasan en primera revisión y "
					+ (total - aprobados) + " pasan a segunda revisión.");
			btnIniciarRevision.setEnabled(true);
		}
	}
}
