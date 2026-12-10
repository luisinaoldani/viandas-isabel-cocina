package data;

import entities.*;
import java.sql.*;

public class DataLogin {
    public Usuario autenticar(String email, String password) {
        DbConnector db = DbConnector.getInstancia();
        Connection conn = db.getConn();
        try (PreparedStatement stmt = conn.prepareStatement(
                "SELECT idUsuario, nombre, apellido, email, password, rol FROM usuario WHERE email = ?")) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next() || !password.equals(rs.getString("password"))) return null;
                Usuario usuario;
                switch (rs.getString("rol")) {
                    case "Administrador": usuario = new Administrador(); break;
                    case "Empresa": usuario = new Empresa(); break;
                    case "Mayorista": usuario = new Mayorista(); break;
                    default: return null;
                }
                usuario.setIdUsuario(rs.getInt("idUsuario"));
                usuario.setNombre(rs.getString("nombre"));
                usuario.setApellido(rs.getString("apellido"));
                usuario.setEmail(rs.getString("email"));
                usuario.setRol(rs.getString("rol"));
                // Un email duplicado no identifica una cuenta de forma univoca.
                return rs.next() ? null : usuario;
            }
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo iniciar sesion.", e);
        } finally {
            db.releaseConn();
        }
    }

    // Indica si ya hay otro usuario (de cualquier rol) con ese email. idExcluido = 0 si el usuario es nuevo.
    public boolean existeEmail(String email, int idExcluido) {
        DbConnector db = DbConnector.getInstancia();
        Connection conn = db.getConn();
        try (PreparedStatement stmt = conn.prepareStatement(
                "SELECT COUNT(*) FROM usuario WHERE email = ? AND idUsuario <> ?")) {
            stmt.setString(1, email);
            stmt.setInt(2, idExcluido);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo verificar el email.", e);
        } finally {
            db.releaseConn();
        }
    }
}
