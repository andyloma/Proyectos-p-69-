package vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.Locale;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;

import modelo.RegistroGas;
import modelo.ResultadoMecanico;
import modelo.ValidadorRevision;

/**
 * Panel de resultados de UN mecánico (composición visual con WindowBuilder):
 * encabezado con el nombre y la marca, tabla con los 5 autos y sus gases,
 * filas de % de error / tolerancia / estado, y la etiqueta del resultado.
 *
 * Cubre: RF-08, RNF-05, RNF-06 | Diseño: DIS-08
 */
public class PanelMecanico extends JPanel {

	private static final long serialVersionUID = 1L;

	private JLabel lblMecanico;
	private JLabel lblTiempo;
	private JTable tablaGases;
	private JLabel lblResultado;

	/**
	 * Create the panel.
	 */
	public PanelMecanico() {
		setBorder(new CompoundBorder(new LineBorder(new Color(190, 190, 190)), new EmptyBorder(8, 8, 8, 8)));
		setLayout(new BorderLayout(0, 6));

		JPanel panelCabecera = new JPanel();
		add(panelCabecera, BorderLayout.NORTH);
		panelCabecera.setLayout(new BorderLayout(10, 0));

		lblMecanico = new JLabel("Mecánico sin asignar");
		lblMecanico.setFont(new Font("Dialog", Font.BOLD, 14));
		panelCabecera.add(lblMecanico, BorderLayout.CENTER);

		lblTiempo = new JLabel("Sin datos");
		lblTiempo.setForeground(Color.GRAY);
		panelCabecera.add(lblTiempo, BorderLayout.EAST);

		JScrollPane scrollPane = new JScrollPane();
		scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
		scrollPane.setPreferredSize(new Dimension(450, 204));
		add(scrollPane, BorderLayout.CENTER);

		tablaGases = new JTable();
		tablaGases.setModel(new DefaultTableModel(
			new Object[][] {},
			new String[] {
				"Placa", "Lambda", "O2", "N2O", "CO2"
			}
		) {
			private static final long serialVersionUID = 1L;
			boolean[] columnEditables = new boolean[] {
				false, false, false, false, false
			};
			public boolean isCellEditable(int row, int column) {
				return columnEditables[column];
			}
		});
		tablaGases.setRowHeight(22);
		tablaGases.setRowSelectionAllowed(false);
		tablaGases.setFocusable(false);
		tablaGases.getTableHeader().setReorderingAllowed(false);
		tablaGases.setDefaultRenderer(Object.class, new RenderizadorGases());
		scrollPane.setViewportView(tablaGases);

		lblResultado = new JLabel("Sin datos");
		lblResultado.setOpaque(true);
		lblResultado.setBackground(new Color(238, 238, 238));
		lblResultado.setHorizontalAlignment(SwingConstants.CENTER);
		lblResultado.setFont(new Font("Dialog", Font.BOLD, 13));
		lblResultado.setBorder(new EmptyBorder(8, 8, 8, 8));
		add(lblResultado, BorderLayout.SOUTH);
	}

	// ------------------------------------------------------------------
	// Estados del panel (los llama la ventana principal)
	// ------------------------------------------------------------------

	/** Deja el panel como al abrir la aplicación. */
	public void limpiar() {
		lblMecanico.setText("Mecánico sin asignar");
		lblTiempo.setText("Sin datos");
		lblTiempo.setForeground(Color.GRAY);
		vaciarTabla();
		pintarResultado("Sin datos", new Color(238, 238, 238), Color.DARK_GRAY);
	}

	/** El hilo del mecánico ya salió a consultar al servidor y aún no llegan los datos. */
	public void iniciarEspera(String nombre, String marca) {
		lblMecanico.setText(nombre + " — " + marca);
		lblTiempo.setText("Consultando servidor…");
		lblTiempo.setForeground(new Color(120, 90, 0));
		vaciarTabla();
		pintarResultado("Esperando datos del servidor remoto…", new Color(255, 243, 205), new Color(120, 90, 0));
	}

	/** Llenan los datos cuando el hilo del mecánico termina (RF-08). */
	public void mostrarResultado(ResultadoMecanico resultado, int ordenLlegada) {
		DefaultTableModel modelo = (DefaultTableModel) tablaGases.getModel();
		modelo.setRowCount(0);

		for (RegistroGas registro : resultado.getRegistros()) {
			// BOXING: cada valor double se convierte en Double al guardarse en la fila de la tabla
			modelo.addRow(new Object[] { registro.getPlaca(), registro.getLambda(),
					registro.getO2(), registro.getN2o(), registro.getCo2() });
		}

		double[] porcentajes = resultado.getPorcentajesError();
		boolean[] gasFalla = resultado.getGasFalla();
		Object[] filaPorcentaje = new Object[5];
		Object[] filaTolerancia = new Object[5];
		Object[] filaEstado = new Object[5];
		filaPorcentaje[0] = "% de error";
		filaTolerancia[0] = "Tolerancia";
		filaEstado[0] = "Estado";
		for (int gas = 0; gas < ValidadorRevision.CANTIDAD_GASES; gas++) {
			filaPorcentaje[gas + 1] = String.format(Locale.US, "%.0f %%", porcentajes[gas]);
			filaTolerancia[gas + 1] = String.format(Locale.US, "hasta %.0f %%", ValidadorRevision.TOLERANCIA[gas]);
			filaEstado[gas + 1] = gasFalla[gas] ? "Falla" : "Pasa";
		}
		modelo.addRow(filaPorcentaje);
		modelo.addRow(filaTolerancia);
		modelo.addRow(filaEstado);

		// Datos que usa el renderizador para colorear la tabla
		tablaGases.putClientProperty("filasAutos", resultado.getRegistros().size());
		tablaGases.putClientProperty("valoresFalla", resultado.getValoresFalla());
		tablaGases.putClientProperty("gasFalla", gasFalla);

		lblTiempo.setText(String.format(Locale.US, "Datos en %.2f s · llegada n.º %d",
				resultado.getRetardoMs() / 1000.0, ordenLlegada));
		lblTiempo.setForeground(Color.DARK_GRAY);

		if (resultado.isAprobado()) {
			pintarResultado(resultado.getResultado(), new Color(214, 240, 214), new Color(0, 100, 30));
		} else {
			pintarResultado(resultado.getResultado(), new Color(255, 214, 214), new Color(150, 0, 0));
		}
	}

	private void vaciarTabla() {
		((DefaultTableModel) tablaGases.getModel()).setRowCount(0);
		tablaGases.putClientProperty("filasAutos", null);
		tablaGases.putClientProperty("valoresFalla", null);
		tablaGases.putClientProperty("gasFalla", null);
	}

	private void pintarResultado(String texto, Color fondo, Color letra) {
		lblResultado.setText(texto);
		lblResultado.setBackground(fondo);
		lblResultado.setForeground(letra);
	}
}
