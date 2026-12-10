package data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedList;
import entities.Administrador;

public class DataAdministrador {

	public LinkedList<Administrador> getAll() {
		Statement stmt = null;
		ResultSet rs = null;
		LinkedList<Administrador> administradores = new LinkedList<>();

		try {
			stmt = DbConnector.getInstancia().getConn().createStatement();
			rs = stmt.executeQuery(
					"SELECT idUsuario, nombre, apellido, email, rol FROM usuario WHERE rol = 'Administrador'");

			if (rs != null) {
				while (rs.next()) {
					Administrador admin = new Administrador();
					admin.setIdUsuario(rs.getInt("idUsuario"));
					admin.setNombre(rs.getString("nombre"));
					admin.setApellido(rs.getString("apellido"));
					admin.setEmail(rs.getString("email"));
					admin.setRol(rs.getString("rol"));

					administradores.add(admin);
				}
			}

		} catch (SQLException e) {
			throw new RuntimeException("No se pudo obtener el listado de administradores.", e);

		} finally {
			try {
				if (rs != null) { rs.close(); }
				if (stmt != null) { stmt.close(); }
				DbConnector.getInstancia().releaseConn();

			} catch (SQLException e) {
				e.printStackTrace();
			}
		}

		return administradores;
	}

	public Administrador getById(int idUsuario) {
		Administrador admin = null;
		PreparedStatement stmt = null;
		ResultSet rs = null;

		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(
					"SELECT idUsuario, nombre, apellido, email, password, rol "
					+ "FROM usuario "
					+ "WHERE idUsuario = ? AND rol = 'Administrador'");
			stmt.setInt(1, idUsuario);
			rs = stmt.executeQuery();

			if (rs != null && rs.next()) {
				admin = new Administrador();
				admin.setIdUsuario(rs.getInt("idUsuario"));
				admin.setNombre(rs.getString("nombre"));
				admin.setApellido(rs.getString("apellido"));
				admin.setEmail(rs.getString("email"));
				admin.setPassword(rs.getString("password"));
				admin.setRol(rs.getString("rol"));

			}

		} catch (SQLException e) {
			throw new RuntimeException("No se pudo obtener el administrador solicitado.", e);

		} finally {
			try {
				if (rs != null) { rs.close(); }
				if (stmt != null) { stmt.close(); }
				DbConnector.getInstancia().releaseConn();

			} catch (SQLException e) {
				e.printStackTrace();
			}
		}

		return admin;
	}

	public Administrador setAdministrador(Administrador admin) {
		Connection conn = DbConnector.getInstancia().getConn();
		PreparedStatement stmt = null;
		ResultSet rs = null;

		try {
			stmt = conn.prepareStatement(
					"INSERT INTO usuario (nombre, apellido, email, password, rol) VALUES (?, ?, ?, ?, ?)",
					Statement.RETURN_GENERATED_KEYS);
			stmt.setString(1, admin.getNombre());
			stmt.setString(2, admin.getApellido());
			stmt.setString(3, admin.getEmail());
			stmt.setString(4, admin.getPassword());
			stmt.setString(5, admin.getRol());
			
			stmt.executeUpdate();

			rs = stmt.getGeneratedKeys();
			if (rs != null && rs.next()) {
				int nuevoId = rs.getInt(1);
				admin.setIdUsuario(nuevoId);
			}

		} catch (SQLException e) {
			throw new RuntimeException("No se pudo guardar el administrador.", e);
		} finally {
			try {
				if (rs != null) { rs.close(); }
				if (stmt != null) { stmt.close(); }
				DbConnector.getInstancia().releaseConn();

			} catch (SQLException e) {
				e.printStackTrace();
			}
		}

		return admin;
	}

	public void updateById(Administrador admin) {
		PreparedStatement stmt = null;

		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(
					"UPDATE usuario SET nombre = ?, apellido = ?, email = ?, password = ? "
					+ "WHERE idUsuario = ? AND rol = 'Administrador'");
			stmt.setString(1, admin.getNombre());
			stmt.setString(2, admin.getApellido());
			stmt.setString(3, admin.getEmail());
			stmt.setString(4, admin.getPassword());
			stmt.setInt(5, admin.getIdUsuario());

			stmt.executeUpdate();

		} catch (SQLException e) {
			throw new RuntimeException("No se pudo actualizar el administrador.", e);
		} finally {
			try {
				if (stmt != null) { stmt.close(); }
				DbConnector.getInstancia().releaseConn();

			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}

	/** Devuelve false si no se borro (por ejemplo, porque es el ultimo administrador). */
	public boolean deleteById(Administrador admin) {
		PreparedStatement stmt = null;

		try {
			// La subconsulta evita borrar al ultimo administrador aunque haya dos pedidos simultaneos.
			stmt = DbConnector.getInstancia().getConn().prepareStatement(
					"DELETE FROM usuario WHERE idUsuario = ? AND rol = 'Administrador' "
					+ "AND (SELECT total FROM (SELECT COUNT(*) AS total FROM usuario WHERE rol = 'Administrador') t) > 1");
			stmt.setInt(1, admin.getIdUsuario());
			return stmt.executeUpdate() == 1;

		} catch (SQLException e) {
			throw new RuntimeException("No se pudo eliminar el administrador.", e);
		} finally {
			try {
				if (stmt != null) { stmt.close(); }
				DbConnector.getInstancia().releaseConn();

			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}

}
