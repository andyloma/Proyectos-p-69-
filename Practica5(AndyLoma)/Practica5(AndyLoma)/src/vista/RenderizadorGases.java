package vista;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.util.Locale;

import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * Da formato a la tabla de cada mecánico: resalta en rojo los valores de gases
 * que superan el parámetro de falla y colorea las filas de % de error,
 * tolerancia y estado.
 *
 * Cubre: RF-08, RNF-06 | Diseño: DIS-08
 */
public class RenderizadorGases extends DefaultTableCellRenderer {

	private static final long serialVersionUID = 1L;

	private static final Color FONDO_FALLA = new Color(255, 225, 225);
	private static final Color TEXTO_FALLA = new Color(150, 0, 0);
	private static final Color TEXTO_OK = new Color(0, 110, 40);
	private static final Color FONDO_RESUMEN = new Color(238, 238, 238);

	public RenderizadorGases() {
		setBorder(new EmptyBorder(0, 6, 0, 6));
	}

	@Override
	public Component getTableCellRendererComponent(JTable tabla, Object valor,
			boolean seleccionada, boolean conFoco, int fila, int columna) {

		String texto;
		if (valor instanceof Double) {
			// UNBOXING: el Double de la celda se usa como double dentro de String.format
			texto = String.format(Locale.US, "%.2f", (Double) valor);
		} else {
			texto = String.valueOf(valor);
		}

		Component celda = super.getTableCellRendererComponent(
				tabla, texto, false, false, fila, columna);
		setHorizontalAlignment(columna == 0 ? LEFT : CENTER);

		// Datos que la tabla recibe desde PanelMecanico.mostrarResultado
		Integer autos = (Integer) tabla.getClientProperty("filasAutos");
		int cantidadAutos = (autos == null) ? 0 : autos; // UNBOXING: Integer -> int
		boolean[][] valoresFalla = (boolean[][]) tabla.getClientProperty("valoresFalla");
		boolean[] gasFalla = (boolean[]) tabla.getClientProperty("gasFalla");

		int gas = columna - 1;
		celda.setBackground(Color.WHITE);
		celda.setForeground(Color.BLACK);
		celda.setFont(tabla.getFont().deriveFont(Font.PLAIN));

		if (valoresFalla != null && gasFalla != null) {
			if (fila < cantidadAutos) {
				// Fila de un auto: resalta el valor que supera el parámetro de falla
				if (gas >= 0 && valoresFalla[fila][gas]) {
					celda.setBackground(FONDO_FALLA);
					celda.setForeground(TEXTO_FALLA);
					celda.setFont(tabla.getFont().deriveFont(Font.BOLD));
				}
			} else {
				// Filas de resumen: % de error, tolerancia y estado de cada gas
				celda.setBackground(FONDO_RESUMEN);
				celda.setFont(tabla.getFont().deriveFont(Font.BOLD));
				boolean filaPorcentaje = (fila == cantidadAutos);
				boolean filaEstado = (fila == cantidadAutos + 2);
				if (gas >= 0 && (filaPorcentaje || filaEstado)) {
					celda.setForeground(gasFalla[gas] ? TEXTO_FALLA : TEXTO_OK);
				}
			}
		}
		return celda;
	}
}
