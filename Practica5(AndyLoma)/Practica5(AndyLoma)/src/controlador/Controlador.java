package controlador;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import modelo.GestorArchivos;
import modelo.Mecanico;
import modelo.ProcesoMecanico;
import modelo.ReceptorResultado;
import modelo.Vehiculo;

public class Controlador {
	public static final int NUMERO_MECANICOS = 10;
	private final GestorArchivos gestorArchivos = new GestorArchivos();
	private ArrayList<Mecanico> mecanicos = new ArrayList<Mecanico>();
	private ArrayList<Thread> hilos = new ArrayList<Thread>();

	public ArrayList<Mecanico> cargarMecanicos() throws IOException {
		String rutaMecanicos = gestorArchivos.buscarArchivo(GestorArchivos.ARCHIVO_MECANICOS);
		if (rutaMecanicos.isEmpty()) {
			throw new IOException("No se encontró el archivo " + GestorArchivos.ARCHIVO_MECANICOS + ". Colóquelo en la carpeta del proyecto.");
		}
		String rutaVehiculos = gestorArchivos.buscarArchivo(GestorArchivos.ARCHIVO_VEHICULOS);
		if (rutaVehiculos.isEmpty()) {
			throw new IOException("No se encontró el archivo " + GestorArchivos.ARCHIVO_VEHICULOS + ". Colóquelo en la carpeta del proyecto.");
		}

		ArrayList<Mecanico> lista = gestorArchivos.leerMecanicos(rutaMecanicos);
		ArrayList<Vehiculo> disponibles = gestorArchivos.leerVehiculos(rutaVehiculos);

		if (lista.size() != NUMERO_MECANICOS) {
			throw new IllegalStateException(GestorArchivos.ARCHIVO_MECANICOS + " debe tener exactamente " + NUMERO_MECANICOS + " mecánicos y tiene " + lista.size() + ".");
		}

		asignarLotes(lista, disponibles);
		mecanicos = lista;
		return mecanicos;
	}

	private void asignarLotes(ArrayList<Mecanico> lista, ArrayList<Vehiculo> disponibles) {
		StringBuilder problemas = new StringBuilder();

		for (Mecanico mecanico : lista) {
			Iterator<Vehiculo> it = disponibles.iterator();
			while (it.hasNext() && mecanico.getLote().size() < Mecanico.AUTOS_POR_LOTE) {
				Vehiculo vehiculo = it.next();
				if (vehiculo.getMarca().equalsIgnoreCase(mecanico.getMarca())) {
					mecanico.agregarVehiculo(vehiculo);
					it.remove();
				}
			}
			int asignados = mecanico.getLote().size();
			if (asignados < Mecanico.AUTOS_POR_LOTE) {
				problemas.append("\n• ").append(mecanico.getMarca()).append(": ").append(mecanico.getNombre()).append(" necesita ").append(Mecanico.AUTOS_POR_LOTE).append(" autos y solo hay ").append(asignados).append(".");
			}
		}

		if (problemas.length() > 0) {
			throw new IllegalStateException("No hay autos suficientes en " + GestorArchivos.ARCHIVO_VEHICULOS + " para completar todos los lotes:" + problemas);
		}
	}

	public void iniciarRevision(ReceptorResultado receptor) {
		hilos = new ArrayList<Thread>();
		for (Mecanico mecanico : mecanicos) {
			ProcesoMecanico proceso = new ProcesoMecanico(mecanico, receptor);
			hilos.add(new Thread(proceso, "Hilo-" + mecanico.getNombre()));
		}
		for (Thread hilo : hilos) {
			hilo.start();
		}
	}

	public ArrayList<Mecanico> getMecanicos() {
		return mecanicos;
	}
}
