package modelo;

import java.util.Random;

public class GeneradorDatos {
	public static final int RETARDO_MAXIMO_MS = 3000;
	private static final double[] PROBABILIDAD_FALLA = { 0.35, 0.20, 0.45, 0.30 };
	private final Random azar = new Random();

	public RegistroGas generarValoresGas(Vehiculo vehiculo) {
		double lambda = valorAleatorio(PROBABILIDAD_FALLA[ValidadorRevision.LAMBDA], 0.85, 1.00, 1.01, 1.15);
		double o2 = valorAleatorio(PROBABILIDAD_FALLA[ValidadorRevision.O2], 0.10, 1.99, 2.00, 4.50);
		double n2o = valorAleatorio(PROBABILIDAD_FALLA[ValidadorRevision.N2O], 5.00, 39.99, 40.00, 80.00);
		double co2 = valorAleatorio(PROBABILIDAD_FALLA[ValidadorRevision.CO2], 8.00, 14.99, 15.00, 18.00);
		return new RegistroGas(vehiculo.getPlaca(), lambda, o2, n2o, co2);
	}

	public int simularRetardo() throws InterruptedException {
		int milisegundos = azar.nextInt(RETARDO_MAXIMO_MS + 1);
		Thread.sleep(milisegundos);
		return milisegundos;
	}

	private double valorAleatorio(double probabilidadFalla, double minPasa, double maxPasa, double minFalla, double maxFalla) {
		double minimo = minPasa;
		double maximo = maxPasa;
		if (azar.nextDouble() < probabilidadFalla) {
			minimo = minFalla;
			maximo = maxFalla;
		}
		double valor = minimo + azar.nextDouble() * (maximo - minimo);
		return Math.round(valor * 100.0) / 100.0;
	}
}
