package data;

import entities.DetallePedido;
import entities.Pedido;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedList;

public class DataPedido {

	private DataDetallePedido dataDetallePedido = new DataDetallePedido();

	public Pedido setPedido(Pedido pedido) {
		Connection conn = DbConnector.getInstancia().getConn();
		PreparedStatement stmt = null;
		ResultSet rs = null;

		try {
			conn.setAutoCommit(false);

			stmt = conn.prepareStatement(
					"INSERT INTO pedido (fechaRealizado, fechaEntrega, fechaCancelacion, estado, idCliente) VALUES (?, ?, ?, ?, ?)",
					Statement.RETURN_GENERATED_KEYS);

			stmt.setDate(1, pedido.getFechaRealizado() != null ? Date.valueOf(pedido.getFechaRealizado()) : null);
			stmt.setDate(2, pedido.getFechaEntrega() != null ? Date.valueOf(pedido.getFechaEntrega()) : null);
			stmt.setDate(3, pedido.getFechaCancelacion() != null ? Date.valueOf(pedido.getFechaCancelacion()) : null);
			stmt.setString(4, pedido.getEstado());
			stmt.setInt(5, pedido.getIdCliente());

			stmt.executeUpdate();

			rs = stmt.getGeneratedKeys();
			if (rs != null && rs.next()) {
				int numero = rs.getInt(1);
				pedido.setNumero(numero);

				for (DetallePedido detalle : pedido.getDetalles()) {
					dataDetallePedido.setDetallePedido(conn, numero, detalle);
				}
			}

			conn.commit();

		} catch (SQLException | RuntimeException e) {
			try {
				conn.rollback();
				
			} catch (SQLException ex) {
				ex.printStackTrace();
				
			}
			throw new RuntimeException("No se pudo registrar el pedido.", e);

		} finally {
			try {
				if (rs != null) { rs.close(); }
				if (stmt != null) { stmt.close(); }
				conn.setAutoCommit(true);
				DbConnector.getInstancia().releaseConn();

			} catch (SQLException e) {
				e.printStackTrace();
			}
		}

		return pedido;
	}

	public LinkedList<Pedido> getAll() {
		return getAll(null);
	}

	public LinkedList<Pedido> getAll(String estadoFiltro) {
		return getAll(estadoFiltro, null);
	}

	public LinkedList<Pedido> getAll(String estadoFiltro, Integer idCliente) {
		LinkedList<Pedido> pedidos = new LinkedList<>();
		PreparedStatement stmt = null;
		ResultSet rs = null;

		try {
			String sql = "SELECT numero, fechaRealizado, fechaEntrega, fechaCancelacion, estado, idCliente FROM pedido WHERE (? IS NULL OR idCliente = ?)";
			if (estadoFiltro != null && !estadoFiltro.isEmpty()) {
				sql += " AND estado = ?";
			}
			sql += " ORDER BY fechaEntrega ASC";

			stmt = DbConnector.getInstancia().getConn().prepareStatement(sql);
			stmt.setObject(1, idCliente, java.sql.Types.INTEGER);
			stmt.setObject(2, idCliente, java.sql.Types.INTEGER);
			if (estadoFiltro != null && !estadoFiltro.isEmpty()) {
				stmt.setString(3, estadoFiltro);
			}
			rs = stmt.executeQuery();

			while (rs.next()) {
				Pedido p = new Pedido();
				p.setNumero(rs.getInt("numero"));
				p.setIdCliente(rs.getInt("idCliente"));
				p.setFechaRealizado(rs.getDate("fechaRealizado") != null ? rs.getDate("fechaRealizado").toLocalDate() : null);
				p.setFechaEntrega(rs.getDate("fechaEntrega") != null ? rs.getDate("fechaEntrega").toLocalDate() : null);
				p.setFechaCancelacion(rs.getDate("fechaCancelacion") != null ? rs.getDate("fechaCancelacion").toLocalDate() : null);
				p.setEstado(rs.getString("estado"));
				pedidos.add(p);
			}

		} catch (SQLException e) {
			throw new RuntimeException("No se pudo obtener el listado de pedidos.", e);

		} finally {
			try {
				if (rs != null) { rs.close(); }
				if (stmt != null) { stmt.close(); }
				DbConnector.getInstancia().releaseConn();

			} catch (SQLException e) {
				e.printStackTrace();
			}
		}

		return pedidos;
	}

	public Pedido getById(int numero) {
		Pedido p = null;
		PreparedStatement stmt = null;
		ResultSet rs = null;

		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(
					"SELECT numero, fechaRealizado, fechaEntrega, fechaCancelacion, estado, idCliente FROM pedido WHERE numero = ?");
			stmt.setInt(1, numero);
			rs = stmt.executeQuery();

			if (rs != null && rs.next()) {
				p = new Pedido();
				p.setNumero(rs.getInt("numero"));
				p.setIdCliente(rs.getInt("idCliente"));
				p.setFechaRealizado(rs.getDate("fechaRealizado") != null ? rs.getDate("fechaRealizado").toLocalDate() : null);
				p.setFechaEntrega(rs.getDate("fechaEntrega") != null ? rs.getDate("fechaEntrega").toLocalDate() : null);
				p.setFechaCancelacion(rs.getDate("fechaCancelacion") != null ? rs.getDate("fechaCancelacion").toLocalDate() : null);
				p.setEstado(rs.getString("estado"));
			}

		} catch (SQLException e) {
			throw new RuntimeException("No se pudo obtener el pedido solicitado.", e);

		} finally {
			try {
				if (rs != null) { rs.close(); }
				if (stmt != null) { stmt.close(); }
				DbConnector.getInstancia().releaseConn();

			} catch (SQLException e) {
				e.printStackTrace();
			}
		}

		if (p != null) {
			p.setDetalles(dataDetallePedido.getByPedido(numero));
		}

		return p;
	}

	public void update(Pedido pedido) {
		Connection conn = DbConnector.getInstancia().getConn();
		PreparedStatement stmtUpdate = null;

		try {
			conn.setAutoCommit(false);

            try (PreparedStatement bloqueo = conn.prepareStatement(
                    "SELECT estado FROM pedido WHERE numero = ? FOR UPDATE")) {
                bloqueo.setInt(1, pedido.getNumero());
                try (ResultSet estado = bloqueo.executeQuery()) {
                    if (!estado.next() || !"PENDIENTE_CONFIRMACION".equals(estado.getString("estado"))) {
                        throw new IllegalArgumentException("El pedido ya no esta pendiente. Recargue el listado.");
                    }
                }
            }
            stmtUpdate = conn.prepareStatement("UPDATE pedido SET fechaEntrega = ? WHERE numero = ?");
			stmtUpdate.setDate(1, Date.valueOf(pedido.getFechaEntrega()));
			stmtUpdate.setInt(2, pedido.getNumero());
			stmtUpdate.executeUpdate();

			dataDetallePedido.deleteByPedido(conn, pedido.getNumero());

			for (DetallePedido detalle : pedido.getDetalles()) {
				dataDetallePedido.setDetallePedido(conn, pedido.getNumero(), detalle);
			}

			conn.commit();

		} catch (SQLException | RuntimeException e) {
			try {
				conn.rollback();
				
			} catch (SQLException ex) {
				ex.printStackTrace();
				
			}
			if (e instanceof IllegalArgumentException) { throw (IllegalArgumentException) e; }
			throw new RuntimeException("No se pudo actualizar el pedido.", e);

		} finally {
			try {
				if (stmtUpdate != null) { stmtUpdate.close(); }
				conn.setAutoCommit(true);
				DbConnector.getInstancia().releaseConn();

			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}
	

	public void cancelar(int numero) {
		PreparedStatement stmt = null;

		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(
					"UPDATE pedido SET estado = 'CANCELADO', fechaCancelacion = ? "
					+ "WHERE numero = ? AND estado IN ('PENDIENTE_CONFIRMACION', 'CONFIRMADO')");
			stmt.setDate(1, Date.valueOf(java.time.LocalDate.now()));
			stmt.setInt(2, numero);
			int filasAfectadas = stmt.executeUpdate();

			if (filasAfectadas == 0) {
				throw new RuntimeException("No se pudo cancelar el pedido: no existe o no esta en un estado que permita cancelarlo.");
			}

		} catch (SQLException e) {
			throw new RuntimeException("No se pudo cancelar el pedido.", e);

		} finally {
			try {
				if (stmt != null) { stmt.close(); }
				DbConnector.getInstancia().releaseConn();

			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
	}

	public void confirmar(int numero) {
		PreparedStatement stmt = null;

		try {
			stmt = DbConnector.getInstancia().getConn().prepareStatement(
					"UPDATE pedido SET estado = 'CONFIRMADO' "
					+ "WHERE numero = ? AND estado = 'PENDIENTE_CONFIRMACION' AND fechaEntrega >= ?");
			stmt.setInt(1, numero);
			stmt.setDate(2, Date.valueOf(java.time.LocalDate.now().plusDays(1)));
			int filasAfectadas = stmt.executeUpdate();

			if (filasAfectadas == 0) {
				throw new RuntimeException("No se pudo confirmar el pedido: no existe, no esta pendiente o la fecha de entrega debe ser a partir de mañana.");
			}

		} catch (SQLException e) {
			throw new RuntimeException("No se pudo confirmar el pedido.", e);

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