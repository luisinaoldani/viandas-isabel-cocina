package logic;

import data.DataIngrediente;
import entities.Ingrediente;
import java.util.LinkedList;


public class IngredienteService {
	
	private DataIngrediente dataIngrediente = new DataIngrediente();
	
	public LinkedList<Ingrediente> listar(){
		return dataIngrediente.getAll();
	}

	public Ingrediente buscarPorId(int idIngrediente) {
		return dataIngrediente.getById(idIngrediente);
	}
	
	public void guardar(int idIngrediente, String codigo, String nombre, Double stock, String unidadMedida) {

		if (codigo == null || codigo.trim().isEmpty()) {
			throw new IllegalArgumentException("El codigo es obligatorio.");
		}
		codigo = codigo.trim();
		if (codigo.length() > 100) {
			throw new IllegalArgumentException("El codigo no puede superar los 100 caracteres.");
		}

		if (nombre == null || nombre.trim().isEmpty()) {
			throw new IllegalArgumentException("El nombre es obligatorio.");
		}
		nombre = nombre.trim();
		if (nombre.length() > 100) {
			throw new IllegalArgumentException("El nombre no puede superar los 100 caracteres.");
		}

		if (unidadMedida == null || unidadMedida.trim().isEmpty()) {
			throw new IllegalArgumentException("La unidad de medida es obligatoria.");
		}
		unidadMedida = unidadMedida.trim();
		if (unidadMedida.length() > 100) {
			throw new IllegalArgumentException("La unidad de medida no puede superar los 100 caracteres.");
		}

		if (stock == null || stock.isNaN() || stock.isInfinite() || stock < 0) {
			throw new IllegalArgumentException("El stock debe ser un numero mayor o igual a 0.");
		}

		for (Ingrediente otro : dataIngrediente.getAll()) {
			if (otro.getIdIngrediente() != idIngrediente && otro.getCodigo().equalsIgnoreCase(codigo)) {
				throw new IllegalArgumentException("Ya existe un ingrediente con el codigo " + codigo + ".");
			}
		}

		Ingrediente existente = dataIngrediente.getById(idIngrediente);
		
		if (existente == null) {
			Ingrediente nuevo = new Ingrediente(codigo, nombre, stock, unidadMedida);
			dataIngrediente.setIngrediente(nuevo);
		} else {
			existente.setCodigo(codigo);
			existente.setNombre(nombre);
			existente.setStock(stock);
			existente.setUnidadMedida(unidadMedida);
			dataIngrediente.updateByCodigo(existente);
		}
	}
	
	public void eliminar(int idIngrediente) {
		Ingrediente ingrediente = dataIngrediente.getById(idIngrediente);
		if (ingrediente == null) {
			throw new IllegalArgumentException("El ingrediente no existe.");
		}
		dataIngrediente.deleteByCodigo(ingrediente);
	}
}
