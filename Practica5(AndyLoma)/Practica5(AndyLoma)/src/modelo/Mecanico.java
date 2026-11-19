package modelo;

import java.util.ArrayList;

public class Mecanico {
	public static final int AUTOS_POR_LOTE = 5;
	private String nombre;
	private String marca;
	private ArrayList<Vehiculo> lote = new ArrayList<Vehiculo>();

	public Mecanico(String nombre, String marca) {
		this.nombre = nombre;
		this.marca = marca;
	}

	public String getNombre() {
		return nombre;
	}

	public String getMarca() {
		return marca;
	}

	public ArrayList<Vehiculo> getLote() {
		return lote;
	}

	public void agregarVehiculo(Vehiculo vehiculo) {
		lote.add(vehiculo);
	}
}