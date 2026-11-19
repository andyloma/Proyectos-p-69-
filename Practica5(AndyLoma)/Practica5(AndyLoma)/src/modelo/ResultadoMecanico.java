package modelo;

import java.util.ArrayList;

public class ResultadoMecanico {
	private Mecanico mecanico;
	private ArrayList<RegistroGas> registros;
	private double[] porcentajesError;
	private boolean[] gasFalla;
	private boolean[][] valoresFalla;
	private String resultado;
	private boolean aprobado;
	private int retardoMs;

	public ResultadoMecanico(Mecanico mecanico, ArrayList<RegistroGas> registros, double[] porcentajesError, boolean[] gasFalla, boolean[][] valoresFalla, String resultado, boolean aprobado, int retardoMs) {
		this.mecanico = mecanico;
		this.registros = registros;
		this.porcentajesError = porcentajesError;
		this.gasFalla = gasFalla;
		this.valoresFalla = valoresFalla;
		this.resultado = resultado;
		this.aprobado = aprobado;
		this.retardoMs = retardoMs;
	}

	public Mecanico getMecanico() {
		return mecanico;
	}

	public ArrayList<RegistroGas> getRegistros() {
		return registros;
	}

	public double[] getPorcentajesError() {
		return porcentajesError;
	}

	public boolean[] getGasFalla() {
		return gasFalla;
	}

	public boolean[][] getValoresFalla() {
		return valoresFalla;
	}

	public String getResultado() {
		return resultado;
	}

	public boolean isAprobado() {
		return aprobado;
	}

	public int getRetardoMs() {
		return retardoMs;
	}
}