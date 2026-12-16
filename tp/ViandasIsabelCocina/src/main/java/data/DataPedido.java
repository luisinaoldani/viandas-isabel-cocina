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
            try (PreparedStatement lock = conn.prepareStatement("SELECT idUsuario FROM usuario WHERE idUsuario = ? FOR UPDATE")) {
                lock.setInt(1, pedido.getIdCliente());
                try (ResultSet usuario = lock.executeQuery()) {
                    if (!usuario.next()) throw new IllegalArgumentException("Cliente no disponible.");
                }
            }
            try (PreparedStatement existente = conn.prepareStatement("SELECT numero FROM pedido WHERE idCliente = ? AND estado = 'CARRITO' FOR UPDATE")) {
                existente.setInt(1, pedido.getIdCliente());
                try (ResultSet carrito = existente.executeQuery()) {
                    if (carrito.next()) throw new IllegalArgumentException("Ya tenes un carrito. Abri Carrito para continuar con las viandas guardadas.");
                }
            }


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
			if (e instanceof IllegalArgumentException) throw (IllegalArgumentException) e;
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

	public LinkedList<Pedido> getAll(String estadoFiltro, Integer idCliente) {
		LinkedList<Pedido> pedidos = new LinkedList<>();
		PreparedStatement stmt = null;
		ResultSet rs = null;

		try {
			String sql = "SELECT numero, fechaRealizado, fechaEntrega, fechaCancelacion, estado, idCliente FROM pedido WHERE (? IS NULL OR idCliente = ?)";
			if (idCliente == null || !"CARRITO".equals(estadoFiltro)) { sql += " AND estado <> 'CARRITO'"; }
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
                    if (!estado.next() || !"CARRITO".equals(estado.getString("estado"))) {
                        throw new IllegalArgumentException("El carrito ya fue enviado o cancelado. Recargue el listado.");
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


	public void cancelar(int numero, boolean administrador) {
		Connection conn = DbConnector.getInstancia().getConn();

		try {
			conn.setAutoCommit(false);

			String estadoAnterior;
			try (PreparedStatement bloqueo = conn.prepareStatement(
					"SELECT estado FROM pedido WHERE numero = ? FOR UPDATE")) {
				bloqueo.setInt(1, numero);
				try (ResultSet rs = bloqueo.executeQuery()) {
					if (!rs.next()) {
						throw new RuntimeException("No se pudo cancelar el pedido: no existe o no esta en un estado que permita cancelarlo.");
					}
					estadoAnterior = rs.getString("estado");
				}
			}

			try (PreparedStatement stmt = conn.prepareStatement(
					"UPDATE pedido SET estado = 'CANCELADO', fechaCancelacion = ? "
					+ "WHERE numero = ? AND " + (administrador
							? "(estado = 'CONFIRMADO' AND fechaEntrega >= ?)"
							: "(estado = 'CARRITO' OR (estado IN ('PENDIENTE_CONFIRMACION', 'CONFIRMADO') AND fechaEntrega > ?))"))) {
				stmt.setDate(1, Date.valueOf(java.time.LocalDate.now()));
				stmt.setInt(2, numero);
				stmt.setDate(3, Date.valueOf(java.time.LocalDate.now()));
				if (stmt.executeUpdate() == 0) {
					throw new RuntimeException("No se pudo cancelar el pedido: no existe o no esta en un estado que permita cancelarlo.");
				}
			}

			if ("CONFIRMADO".equals(estadoAnterior)) {
				try (PreparedStatement stmt = conn.prepareStatement(
						"UPDATE ingrediente i JOIN (SELECT iv.idIngrediente, SUM(iv.cantidad * dp.cantidad) AS total "
						+ "FROM detalle_pedido dp JOIN ingrediente_vianda iv ON iv.idVianda = dp.idVianda "
						+ "WHERE dp.numero = ? GROUP BY iv.idIngrediente) n ON n.idIngrediente = i.idIngrediente "
						+ "SET i.stock = i.stock + n.total")) {
					stmt.setInt(1, numero);
					stmt.executeUpdate();
				}
			}

			conn.commit();

		} catch (SQLException | RuntimeException e) {
			try {
				conn.rollback();
			} catch (SQLException ex) {
				ex.printStackTrace();
			}
			if (e instanceof RuntimeException) throw (RuntimeException) e;
			throw new RuntimeException("No se pudo cancelar el pedido.", e);

		} finally {
			try {
				conn.setAutoCommit(true);
			} catch (SQLException e) {
				e.printStackTrace();
			}
			DbConnector.getInstancia().releaseConn();
		}
	}

public void confirmar(int numero) {
		Connection conn = DbConnector.getInstancia().getConn();

		try {
			conn.setAutoCommit(false);

			try (PreparedStatement stmt = conn.prepareStatement(
					"UPDATE pedido SET estado = 'CONFIRMADO' "
					+ "WHERE numero = ? AND estado = 'PENDIENTE_CONFIRMACION' AND fechaEntrega >= ?")) {
				stmt.setInt(1, numero);
				stmt.setDate(2, Date.valueOf(java.time.LocalDate.now().plusDays(1)));
				if (stmt.executeUpdate() == 0) {
					throw new RuntimeException("No se pudo confirmar el pedido: no existe, no esta pendiente o la fecha de entrega debe ser a partir de mañana.");
				}
			}

			String necesarios = "SELECT iv.idIngrediente, SUM(iv.cantidad * dp.cantidad) AS total "
					+ "FROM detalle_pedido dp JOIN ingrediente_vianda iv ON iv.idVianda = dp.idVianda "
					+ "WHERE dp.numero = ? GROUP BY iv.idIngrediente";

			try (PreparedStatement stmt = conn.prepareStatement(
					"SELECT i.nombre FROM ingrediente i JOIN (" + necesarios + ") n ON n.idIngrediente = i.idIngrediente "
					+ "WHERE i.stock < n.total FOR UPDATE")) {
				stmt.setInt(1, numero);
				try (ResultSet rs = stmt.executeQuery()) {
					if (rs.next()) {
						throw new RuntimeException("No hay stock suficiente de " + rs.getString("nombre") + " para confirmar el pedido.");
					}
				}
			}

			try (PreparedStatement stmt = conn.prepareStatement(
					"UPDATE ingrediente i JOIN (" + necesarios + ") n ON n.idIngrediente = i.idIngrediente "
					+ "SET i.stock = i.stock - n.total")) {
				stmt.setInt(1, numero);
				stmt.executeUpdate();
			}

			conn.commit();

		} catch (SQLException | RuntimeException e) {
			try {
				conn.rollback();
			} catch (SQLException ex) {
				ex.printStackTrace();
			}
			if (e instanceof RuntimeException) throw (RuntimeException) e;
			throw new RuntimeException("No se pudo confirmar el pedido.", e);

		} finally {
			try {
				conn.setAutoCommit(true);
			} catch (SQLException e) {
				e.printStackTrace();
			}
			DbConnector.getInstancia().releaseConn();
		}
	}

    public void enviar(int numero) {
        DbConnector db = DbConnector.getInstancia();
        Connection conn = db.getConn();
        try (PreparedStatement stmt = conn.prepareStatement(
                "UPDATE pedido SET estado = 'PENDIENTE_CONFIRMACION' "
                + "WHERE numero = ? AND estado = 'CARRITO' AND fechaEntrega >= ? "
                + "AND EXISTS (SELECT 1 FROM detalle_pedido d WHERE d.numero = pedido.numero) "
                + "AND NOT EXISTS (SELECT 1 FROM detalle_pedido d JOIN vianda v ON v.idVianda = d.idVianda "
                + "WHERE d.numero = pedido.numero AND v.activa = 0)")) {
            stmt.setInt(1, numero);
            stmt.setDate(2, Date.valueOf(java.time.LocalDate.now().plusDays(1)));
            if (stmt.executeUpdate() != 1) {
                throw new IllegalArgumentException("No se pudo enviar. Verifique que siga en carrito, tenga viandas activas y entrega a partir de mañana.");
            }
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo enviar el pedido.", e);
        } finally {
            db.releaseConn();
        }
    }

    public void rechazar(int numero) {
        DbConnector db = DbConnector.getInstancia();
        Connection conn = db.getConn();
        try (PreparedStatement stmt = conn.prepareStatement(
                "UPDATE pedido SET estado = 'RECHAZADO' WHERE numero = ? AND estado = 'PENDIENTE_CONFIRMACION'")) {
            stmt.setInt(1, numero);
            if (stmt.executeUpdate() != 1) {
                throw new IllegalArgumentException("Solo se pueden rechazar pedidos pendientes.");
            }
        } catch (SQLException e) {
            throw new RuntimeException("No se pudo rechazar el pedido.", e);
        } finally {
            db.releaseConn();
        }
    }

}