package logic;

import data.DataEmpresa;
import data.DataLogin;
import entities.Empresa;
import java.util.LinkedList;

public class EmpresaService {

	private DataEmpresa dataEmpresa = new DataEmpresa();

	public LinkedList<Empresa> listar() {
		return dataEmpresa.getAll();
	}

	public Empresa buscarPorId(int idUsuario) {
		return dataEmpresa.getById(idUsuario);
	}

	public void guardar(String id, String nombre, String apellido, String email, String password,
			String cuit, String nombreNegocio, String telefono, String domicilio,
			String diaPedidoSemanal, int cantEmpleados) {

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

		if (cuit == null || cuit.trim().isEmpty()) {
			throw new IllegalArgumentException("El CUIT es obligatorio.");
		}
		cuit = cuit.trim();
		if (cuit.length() > 13 || !cuit.replace("-", "").matches("\\d{11}")) {
			throw new IllegalArgumentException("El CUIT debe tener 11 digitos (puede incluir guiones).");
		}

		if (nombreNegocio == null || nombreNegocio.trim().isEmpty()) {
			throw new IllegalArgumentException("El nombre del negocio es obligatorio.");
		}
		nombreNegocio = nombreNegocio.trim();
		if (nombreNegocio.length() > 100) {
			throw new IllegalArgumentException("El nombre del negocio no puede superar los 100 caracteres.");
		}

		if (telefono == null) {
			telefono = "";
		}
		telefono = telefono.trim();
		if (telefono.length() > 15) {
			throw new IllegalArgumentException("El telefono no puede superar los 15 caracteres.");
		}

		if (domicilio == null) {
			domicilio = "";
		}
		domicilio = domicilio.trim();
		if (domicilio.length() > 100) {
			throw new IllegalArgumentException("El domicilio no puede superar los 100 caracteres.");
		}

		boolean diaValido = false;
		for (String dia : new String[] {"Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo"}) {
			if (dia.equals(diaPedidoSemanal)) {
				diaValido = true;
			}
		}
		if (!diaValido) {
			throw new IllegalArgumentException("El dia de pedido semanal no es valido.");
		}

		if (cantEmpleados <= 0) {
			throw new IllegalArgumentException("La cantidad de empleados debe ser mayor a 0.");
		}

		boolean esNuevo = (id == null || id.isEmpty());
		if (esNuevo && (password == null || password.trim().isEmpty())) {
			throw new IllegalArgumentException("La contrasena es obligatoria.");
		}
		// La contrasena no se recorta: el login la compara tal cual fue escrita
		if (password != null && password.length() > 64) {
			throw new IllegalArgumentException("La contrasena no puede superar los 64 caracteres.");
		}

		if (esNuevo) {

			Empresa nueva = new Empresa(nombre, apellido, email, password, "Empresa", cuit, nombreNegocio, telefono,
					domicilio, diaPedidoSemanal, cantEmpleados);
			dataEmpresa.setEmpresa(nueva);

		} else {

			int idEmp = Integer.parseInt(id);
			Empresa existente = dataEmpresa.getById(idEmp);
			if (existente == null) {
				throw new IllegalArgumentException("La empresa no existe.");
			}
			existente.setNombre(nombre);
			existente.setApellido(apellido);
			existente.setEmail(email);
			if (password != null && !password.trim().isEmpty()) {
				existente.setPassword(password);
			}
			existente.setCuit(cuit);
			existente.setNombreNegocio(nombreNegocio);
			existente.setTelefono(telefono);
			existente.setDomicilio(domicilio);
			existente.setDiaPedidoSemanal(diaPedidoSemanal);
			existente.setCantEmpleados(cantEmpleados);
			dataEmpresa.updateById(existente);
		}
	}

	public void eliminar(int idUsuario) {
		Empresa empresa = dataEmpresa.getById(idUsuario);
		if (empresa == null) {
			throw new IllegalArgumentException("La empresa no existe.");
		}
		dataEmpresa.deleteById(empresa);
	}
}
