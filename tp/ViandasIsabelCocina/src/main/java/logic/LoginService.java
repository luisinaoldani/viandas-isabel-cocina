package logic;

import data.DataLogin;
import entities.Usuario;

public class LoginService {

	private DataLogin dataLogin = new DataLogin();

	public Usuario autenticar(String email, String password) {
		if (email == null || email.trim().isEmpty() || password == null || password.isEmpty()) {
			throw new IllegalArgumentException("Complete email y contrasena.");
		}
		return dataLogin.autenticar(email.trim(), password);
	}
}
