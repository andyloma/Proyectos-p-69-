package modelo;

import java.util.ArrayList;

public class ValidadorRevision {
	public static final int LAMBDA = 0;
	public static final int O2 = 1;
	public static final int N2O = 2;
	public static final int CO2 = 3;
	public static final int CANTIDAD_GASES = 4;
	public static final String[] NOMBRES_GAS = { "Lambda", "O2", "N2O", "CO2" };
	public static final double[] TOLERANCIA = { 70, 30, 80, 50 };
	public static final String MENSAJE_APROBADO = "Pasa en Primera Revisión";
	public static final String MENSAJE_REPROBADO = "Segunda Revisión Asignada";
	private static final double[] PARAMETRO_FALLA = { 1, 2, 40, 15 };

	public boolean superaParametro(int gas, double valor) {
		if (gas == LAMBDA) {
			return valor > PARAMETRO_FALLA[LAMBDA];
		}
		return valor >= PARAMETRO_FALLA[gas];
	}

	public double calcularPorcentajeError(ArrayList<Double> valores, int gas) {
		if (valores.isEmpty()) {
			return 0;
		}
		int autosConFalla = 0;
		for (Double valor : valores) {
			if (superaParametro(gas, valor)) {
				autosConFalla++;
			}
		}
		return autosConFalla * 100.0 / valores.size();
	}

	public boolean superaTolerancia(int gas, double porcentajeError) {
		return porcentajeError > TOLERANCIA[gas];
	}

	public String determinarResultadoGas(int gas, double porcentajeError) {
		if (superaTolerancia(gas, porcentajeError)) {
			return MENSAJE_REPROBADO;
		}
		return MENSAJE_APROBADO;
	}

	public String determinarResultado(double[] porcentajesError) {
		for (int gas = 0; gas < CANTIDAD_GASES; gas++) {
			if (superaTolerancia(gas, porcentajesError[gas])) {
				return MENSAJE_REPROBADO;
			}
		}
		return MENSAJE_APROBADO;
	}
}