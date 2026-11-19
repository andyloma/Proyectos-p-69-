package modelo;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;

public class GestorArchivos {
	public static final String ARCHIVO_MECANICOS = "mecanicos.txt";
	public static final String ARCHIVO_VEHICULOS = "vehiculos.txt";

	public String buscarArchivo(String nombreArchivo) {
		File base = new File(System.getProperty("user.dir"));
		File padre = base.getParentFile();
		File[] carpetas = {
				base,
				new File(base, "Practica5"),
				padre,
				padre == null ? null : new File(padre, "Practica5") };

		for (File carpeta : carpetas) {
			if (carpeta == null) {
				continue;
			}
			File candidato = new File(carpeta, nombreArchivo);
			if (candidato.isFile()) {
				return candidato.getAbsolutePath();
			}
		}
		return "";
	}

	public ArrayList<Mecanico> leerMecanicos(String ruta) throws IOException {
		ArrayList<Mecanico> mecanicos = new ArrayList<Mecanico>();
		ArrayList<String> lineas = leerLineas(ruta);

		for (int i = 0; i < lineas.size(); i++) {
			String linea = lineas.get(i).trim();
			if (linea.isEmpty()) {
				continue;
			}
			String[] partes = linea.split("[,;]");
			if (partes.length < 2 || partes[0].trim().isEmpty() || partes[1].trim().isEmpty()) {
				throw new IOException("Línea " + (i + 1) + " de " + ARCHIVO_MECANICOS + " incorrecta: se esperaba \"Nombre,Marca\" y se encontró \"" + linea + "\".");
			}
			mecanicos.add(new Mecanico(partes[0].trim(), partes[1].trim()));
		}
		return mecanicos;
	}

	public ArrayList<Vehiculo> leerVehiculos(String ruta) throws IOException {
		ArrayList<Vehiculo> vehiculos = new ArrayList<Vehiculo>();
		ArrayList<String> lineas = leerLineas(ruta);

		for (int i = 0; i < lineas.size(); i++) {
			String linea = lineas.get(i).trim();
			if (linea.isEmpty()) {
				continue;
			}
			String[] partes = linea.split("[,;]");
			if (partes.length < 2 || partes[0].trim().isEmpty() || partes[1].trim().isEmpty()) {
				throw new IOException("Línea " + (i + 1) + " de " + ARCHIVO_VEHICULOS + " incorrecta: se esperaba \"Marca,Placa\" y se encontró \"" + linea + "\".");
			}
			vehiculos.add(new Vehiculo(partes[1].trim(), partes[0].trim()));
		}
		return vehiculos;
	}

	private ArrayList<String> leerLineas(String ruta) throws IOException {
		String texto;
		try {
			byte[] bytes = Files.readAllBytes(new File(ruta).toPath());
			try {
				texto = StandardCharsets.UTF_8.newDecoder()
						.onMalformedInput(CodingErrorAction.REPORT)
						.onUnmappableCharacter(CodingErrorAction.REPORT)
						.decode(ByteBuffer.wrap(bytes)).toString();
			} catch (CharacterCodingException e) {
				texto = new String(bytes, StandardCharsets.ISO_8859_1);
			}
		} catch (IOException e) {
			throw new IOException("No se pudo leer el archivo \"" + ruta + "\". Verifique que exista y que no esté abierto en otro programa.", e);
		}

		if (texto.startsWith("﻿")) {
			texto = texto.substring(1);
		}

		ArrayList<String> lineas = new ArrayList<String>();
		for (String linea : texto.split("\\R")) {
			lineas.add(linea);
		}
		return lineas;
	}
}