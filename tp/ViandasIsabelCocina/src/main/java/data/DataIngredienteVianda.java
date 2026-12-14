package data;

import entities.Ingrediente;
import entities.IngredienteVianda;
import entities.Vianda;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.LinkedList;

public class DataIngredienteVianda {

	public LinkedList<IngredienteVianda> getAll() {
		Statement stmt = null;
		ResultSet rs = null;
		LinkedList<IngredienteVianda> ingredienteVianda = new LinkedList<>();

		try {
			stmt = DbConnector.getInstancia().getConn().createStatement();
			rs = stmt.executeQuery(
			        "SELECT iv.idIngrediente, iv.idVianda, iv.cantidad, "
			                + "i.codigo AS codigoIngrediente, i.nombre AS nombreIngrediente, i.stock, i.unidadMedida, "
			                + "v.nombre AS nombreVianda, v.descripcion, v.precioUnitario, v.tipo, v.activa "
			                + "FROM ingrediente_vianda iv "
			                + "INNER JOIN ingrediente i ON iv.idIngrediente = i.idIngrediente "
			                + "INNER JOIN vianda v ON iv.idVianda = v.idVianda ");

			if (rs != null) {
				while (rs.next()) {
					Ingrediente i = new Ingrediente();
					i.setIdIngrediente(rs.getInt("idIngrediente"));
					i.setCodigo(rs.getString("codigoIngrediente"));
					i.setNombre(rs.getString("nombreIngrediente"));
					i.setStock(rs.getDouble("stock"));
					i.setUnidadMedida(rs.getString("unidadMedida"));

					Vianda v = new Vianda();
					v.setIdVianda(rs.getInt("idVianda"));
					v.setNombre(rs.getString("nombreVianda"));
					v.setDescripcion(rs.getString("descripcion"));
					v.setPrecioUnitario(rs.getDouble("precioUnitario"));
					v.setTipo(rs.getString("tipo"));
					v.setActiva(rs.getBoolean("activa"));

					IngredienteVianda iv = new IngredienteVianda();
					iv.setIngrediente(i);
					iv.setVianda(v);
					iv.setCantidad(rs.getDouble("cantidad"));

					ingredienteVianda.add(iv);
				}
			}

		} catch (SQLException e) {
			throw new RuntimeException("No se pudo obtener el listado de ingredientes por vianda.", e);

		} finally {
			try {
				if (rs != null) { rs.close(); }
				if (stmt != null) { stmt.close(); }
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		return ingredienteVianda;
	}


	public IngredienteVianda getById(int idIngrediente, int idVianda) {
		IngredienteVianda iv = null;
		PreparedStatement stmt = null;
		ResultSet rs = null;

		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(
			        "SELECT iv.idIngrediente, iv.idVianda, iv.cantidad, "
			        + "i.codigo AS codigoIngrediente, i.nombre AS nombreIngrediente, i.stock, i.unidadMedida, "
			        + "v.nombre AS nombreVianda, v.descripcion, v.precioUnitario, "
			        + "v.tipo, v.activa "
			        + "FROM ingrediente_vianda iv "
			        + "INNER JOIN ingrediente i ON iv.idIngrediente = i.idIngrediente "
			        + "INNER JOIN vianda v ON iv.idVianda = v.idVianda "
			        + "WHERE iv.idIngrediente = ? AND iv.idVianda = ? ");

			stmt.setInt(1, idIngrediente);
			stmt.setInt(2, idVianda);
			rs = stmt.executeQuery();

			if (rs != null && rs.next()) {
				Ingrediente i = new Ingrediente();
				i.setIdIngrediente(rs.getInt("idIngrediente"));
				i.setCodigo(rs.getString("codigoIngrediente"));
				i.setNombre(rs.getString("nombreIngrediente"));
				i.setStock(rs.getDouble("stock"));
				i.setUnidadMedida(rs.getString("unidadMedida"));

				Vianda v = new Vianda();
				v.setIdVianda(rs.getInt("idVianda"));
				v.setNombre(rs.getString("nombreVianda"));
				v.setDescripcion(rs.getString("descripcion"));
				v.setPrecioUnitario(rs.getDouble("precioUnitario"));
				v.setTipo(rs.getString("tipo"));
				v.setActiva(rs.getBoolean("activa"));

				iv = new IngredienteVianda();
				iv.setIngrediente(i);
				iv.setVianda(v);
				iv.setCantidad(rs.getDouble("cantidad"));
			}
		} catch (SQLException e) {
			throw new RuntimeException("No se pudo obtener la relación ingrediente-vianda.", e);

		} finally {
			try {
				if (rs != null) { rs.close(); }
				if (stmt != null) { stmt.close(); }
				DbConnector.getInstancia().releaseConn();

			} catch (SQLException e) {
				e.printStackTrace();
			}
		}

		return iv;
	}

	public IngredienteVianda setIngredienteVianda(IngredienteVianda ingredienteVianda) {
		PreparedStatement stmt = null;
		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(
					"INSERT INTO ingrediente_vianda (idIngrediente, idVianda, cantidad) VALUES (?, ?, ?)");
			stmt.setInt(1, ingredienteVianda.getIngrediente().getIdIngrediente());
			stmt.setInt(2, ingredienteVianda.getVianda().getIdVianda());
			stmt.setDouble(3, ingredienteVianda.getCantidad());

			stmt.executeUpdate();

		} catch (SQLIntegrityConstraintViolationException e) {
			throw new IllegalArgumentException("Ya existe esa relación ingrediente-vianda.", e);

		} catch (SQLException e) {
			throw new RuntimeException("No se pudo guardar la relación ingrediente-vianda.", e);

		} finally {
			try {
				if (stmt != null) { stmt.close(); }
				DbConnector.getInstancia().releaseConn();

			} catch (SQLException e) {
				e.printStackTrace();
			}
		}

		return ingredienteVianda;
	}

	public void delete(int idIngrediente, int idVianda) {
		PreparedStatement stmtDeleteIngredienteVianda = null;
		try {
			stmtDeleteIngredienteVianda = DbConnector.getInstancia().getConn().prepareStatement(
					"DELETE FROM ingrediente_vianda WHERE idIngrediente = ? AND idVianda = ?");
			stmtDeleteIngredienteVianda.setInt(1, idIngrediente);
			stmtDeleteIngredienteVianda.setInt(2, idVianda);
			stmtDeleteIngredienteVianda.executeUpdate();

		} catch (SQLException e) {
			throw new RuntimeException("No se pudo eliminar la relación ingrediente-vianda.", e);
		} finally {
			try {
				if (stmtDeleteIngredienteVianda != null) { stmtDeleteIngredienteVianda.close(); }
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}

	public void update(int idIngrediente, int idVianda, double cantidad) {
		PreparedStatement stmtUpdate = null;
		String sentencia = "UPDATE ingrediente_vianda SET cantidad = ? "
				+ "WHERE idIngrediente = ? AND idVianda = ? ";
		try {
			stmtUpdate = DbConnector.getInstancia().getConn().prepareStatement(sentencia);
			stmtUpdate.setDouble(1, cantidad);
			stmtUpdate.setInt(2, idIngrediente);
			stmtUpdate.setInt(3, idVianda);

			stmtUpdate.executeUpdate();

		} catch (SQLException e) {
			throw new RuntimeException("No se pudo actualizar la relación ingrediente-vianda.", e);
		} finally {
			try {
				if (stmtUpdate != null) { stmtUpdate.close(); }
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}

	public LinkedList<IngredienteVianda> getByVianda(int idVianda) {
		PreparedStatement stmt = null;
		ResultSet rs = null;
		LinkedList<IngredienteVianda> lista = new LinkedList<>();

		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(
			        "SELECT iv.idIngrediente, iv.cantidad, "
			        + "i.codigo AS codigoIngrediente, i.nombre AS nombreIngrediente, i.stock, i.unidadMedida "
			        + "FROM ingrediente_vianda iv "
			        + "INNER JOIN ingrediente i ON iv.idIngrediente = i.idIngrediente "
			        + "WHERE iv.idVianda = ? ");

			stmt.setInt(1, idVianda);
			rs = stmt.executeQuery();

			if (rs != null) {
				while (rs.next()) {
					Ingrediente i = new Ingrediente();
					i.setIdIngrediente(rs.getInt("idIngrediente"));
					i.setCodigo(rs.getString("codigoIngrediente"));
					i.setNombre(rs.getString("nombreIngrediente"));
					i.setStock(rs.getDouble("stock"));
					i.setUnidadMedida(rs.getString("unidadMedida"));

					IngredienteVianda iv = new IngredienteVianda();
					iv.setIngrediente(i);
					iv.setCantidad(rs.getDouble("cantidad"));

					lista.add(iv);
				}
			}

		} catch (SQLException e) {
			throw new RuntimeException("No se pudo obtener los ingredientes de la vianda.", e);

		} finally {
			try {
				if (rs != null) { rs.close(); }
				if (stmt != null) { stmt.close(); }
				DbConnector.getInstancia().releaseConn();
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		return lista;
	}
}