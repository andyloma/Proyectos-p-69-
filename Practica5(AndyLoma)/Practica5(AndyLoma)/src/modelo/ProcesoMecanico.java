package modelo;

import java.util.ArrayList;

public class ProcesoMecanico implements Runnable {
	private final Mecanico mecanico;
	private final ReceptorResultado receptor;
	private final GeneradorDatos generador = new GeneradorDatos();
	private final ValidadorRevision validador = new ValidadorRevision();

	public ProcesoMecanico(Mecanico mecanico, ReceptorResultado receptor) {
		this.mecanico = mecanico;
		this.receptor = receptor;
	}

	@Override
	public void run() {
		try {
			ArrayList<RegistroGas> registros = new ArrayList<RegistroGas>();
			for (Vehiculo vehiculo : mecanico.getLote()) {
				registros.add(generador.generarValoresGas(vehiculo));
			}

			int retardoMs = generador.simularRetardo();
			ResultadoMecanico resultado = calcularResultado(registros, retardoMs);
			receptor.recibir(resultado);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}

	private ResultadoMecanico calcularResultado(ArrayList<RegistroGas> registros, int retardoMs) {
		int cantidadAutos = registros.size();
		double[] porcentajes = new double[ValidadorRevision.CANTIDAD_GASES];
		boolean[] gasFalla = new boolean[ValidadorRevision.CANTIDAD_GASES];
		boolean[][] valoresFalla = new boolean[cantidadAutos][ValidadorRevision.CANTIDAD_GASES];

		for (int gas = 0; gas < ValidadorRevision.CANTIDAD_GASES; gas++) {
			ArrayList<Double> valoresDelGas = new ArrayList<Double>();
			for (int auto = 0; auto < cantidadAutos; auto++) {
				double valor = registros.get(auto).getValor(gas);
				valoresDelGas.add(valor);
				valoresFalla[auto][gas] = validador.superaParametro(gas, valor);
			}
			porcentajes[gas] = validador.calcularPorcentajeError(valoresDelGas, gas);
			gasFalla[gas] = validador.superaTolerancia(gas, porcentajes[gas]);
		}

		String texto = validador.determinarResultado(porcentajes);
		boolean aprobado = texto.equals(ValidadorRevision.MENSAJE_APROBADO);
		return new ResultadoMecanico(mecanico, registros, porcentajes, gasFalla, valoresFalla, texto, aprobado, retardoMs);
	}
}