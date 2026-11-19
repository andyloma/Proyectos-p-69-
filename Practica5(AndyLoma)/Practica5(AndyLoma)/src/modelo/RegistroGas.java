package modelo;

public class RegistroGas {
	private String placa;
	private double lambda;
	private double o2;
	private double n2o;
	private double co2;

	public RegistroGas(String placa, double lambda, double o2, double n2o, double co2) {
		this.placa = placa;
		this.lambda = lambda;
		this.o2 = o2;
		this.n2o = n2o;
		this.co2 = co2;
	}

	public String getPlaca() {
		return placa;
	}

	public double getLambda() {
		return lambda;
	}

	public double getO2() {
		return o2;
	}

	public double getN2o() {
		return n2o;
	}

	public double getCo2() {
		return co2;
	}

	public double getValor(int gas) {
		switch (gas) {
		case ValidadorRevision.LAMBDA:
			return lambda;
		case ValidadorRevision.O2:
			return o2;
		case ValidadorRevision.N2O:
			return n2o;
		default:
			return co2;
		}
	}
}
