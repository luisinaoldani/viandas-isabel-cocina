package logic;

import data.DataAdministrador;
import data.DataLogin;
import entities.Administrador;
import entities.Usuario;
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

		if (nombre == null || nombre.trim().isEmpty()) {
			throw new IllegalArgumentException("El nombre es obligatorio.");
		}
		nombre = nombre.trim();
		if (nombre.length() > 100) {
			throw new IllegalArgumentException("El nombre no puede superar los 100 caracteres.");
		}

		if (apellido == null || apellido.trim().isEmpty()) {
			throw new IllegalArgumentException("El apellido es obligatorio.");
		}
		apellido = apellido.trim();
		if (apellido.length() > 100) {
			throw new IllegalArgumentException("El apellido no puede superar los 100 caracteres.");
		}

		if (email == null || email.trim().isEmpty()) {
			throw new IllegalArgumentException("El email es obligatorio.");
		}
		email = email.trim();
		if (email.length() > 100) {
			throw new IllegalArgumentException("El email no puede superar los 100 caracteres.");
		}
		if (!email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
			throw new IllegalArgumentException("El email no tiene un formato valido.");
		}
		if (new DataLogin().existeEmail(email, (id == null || id.isEmpty()) ? 0 : Integer.parseInt(id))) {
			throw new IllegalArgumentException("Ya existe un usuario con ese email.");
		}

		boolean esNuevo = (id == null || id.isEmpty());
		if (esNuevo && (password == null || password.trim().isEmpty())) {
			throw new IllegalArgumentException("La contrasena es obligatoria.");
		}

		if (password != null && password.length() > 64) {
			throw new IllegalArgumentException("La contrasena no puede superar los 64 caracteres.");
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

	public void eliminar(int idAdministrador, Usuario usuarioActual) {
		if (usuarioActual == null || !"Administrador".equals(usuarioActual.getRol())) {
			throw new SecurityException("Solo un administrador puede eliminar administradores.");
		}
		if (usuarioActual.getIdUsuario() == idAdministrador) {
			throw new IllegalArgumentException("No podes eliminar tu propio usuario administrador.");
		}
		Administrador admin = dataAdministrador.getById(idAdministrador);
		if (admin == null) {
			throw new IllegalArgumentException("El administrador no existe.");
		}
		if (dataAdministrador.getAll().size() <= 1) {
			throw new IllegalArgumentException("No se puede eliminar el ultimo administrador.");
		}
		if (!dataAdministrador.deleteById(admin)) {
			throw new IllegalArgumentException("No se puede eliminar el ultimo administrador.");
		}
	}
}