package logic;

import data.DataAdministrador;
import entities.Administrador;
import java.util.LinkedList;

public class AdministradorService {

	private DataAdministrador dataAdministrador = new DataAdministrador();

	public LinkedList<Administrador> listar() {
		return dataAdministrador.getAll();
	}

	public Administrador buscarPorId(int idAdministrador) {
		return dataAdministrador.getById(idAdministrador);
	}

	public void guardar(String id, String nombre, String apellido, String email, String password) {

		boolean esNuevo = (id == null || id.isEmpty());
		if (esNuevo && (password == null || password.trim().isEmpty())) {
			throw new IllegalArgumentException("La contrasena es obligatoria.");
		}

		if (esNuevo) {

			Administrador nuevo = new Administrador(nombre, apellido, email, password, "Administrador");
			dataAdministrador.setAdministrador(nuevo);

		} else {

			int idAdmin = Integer.parseInt(id);
			Administrador existente = dataAdministrador.getById(idAdmin);
			if (existente == null) {
				throw new IllegalArgumentException("El administrador no existe.");
			}
			existente.setNombre(nombre);
			existente.setApellido(apellido);
			existente.setEmail(email);
			if (password != null && !password.trim().isEmpty()) {
				existente.setPassword(password);
			}
			existente.setRol("Administrador");
			dataAdministrador.updateById(existente);
		}
	}

	public void eliminar(int idAdministrador) {
		Administrador admin = dataAdministrador.getById(idAdministrador);
		dataAdministrador.deleteById(admin);
	}
}
