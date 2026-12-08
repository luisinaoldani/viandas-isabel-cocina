package logic;

import data.DataPedido;
import entities.Pedido;
import entities.DetallePedido;
import java.util.HashMap;
import entities.Usuario;
import entities.Cliente;
import entities.Vianda;
import java.time.LocalDate;
import java.util.LinkedList;
import java.util.Map;

public class PedidoService {

	private DataPedido dataPedido = new DataPedido();
	private ViandaService viandaService = new ViandaService();

	private static final int CANTIDAD_MAXIMA_POR_VIANDA = 1000;

	public LinkedList<Vianda> listarViandasActivas() {
		LinkedList<Vianda> activas = new LinkedList<>();
		for (Vianda v : viandaService.listar()) {
			if (v.isActiva()) {
				activas.add(v);
			}
		}
		return activas;
	}

    public LinkedList<Vianda> listarViandasParaEditar(Pedido pedido) {
        LinkedList<Vianda> viandas = listarViandasActivas();
        for (DetallePedido detalle : pedido.getDetalles()) {
            Vianda vianda = detalle.getVianda();
            viandas.removeIf(actual -> actual.getIdVianda() == vianda.getIdVianda());
            // Mostrar el precio pactado tambien en el formulario de edicion.
            vianda.setPrecioUnitario(detalle.getPrecioUnitario());
            viandas.add(vianda);
        }
        return viandas;
    }

    private void validarUsuario(Usuario usuario) {
        if (usuario == null || usuario.getIdUsuario() <= 0 ||
                !("Administrador".equals(usuario.getRol()) || "Empresa".equals(usuario.getRol()) || "Mayorista".equals(usuario.getRol()))) {
            throw new SecurityException("Debe iniciar sesion.");
        }
    }

    public void validarCliente(Usuario usuario) {
        validarUsuario(usuario);
        if (!(usuario instanceof Cliente)) {
            throw new SecurityException("Inicie sesion como cliente para crear un pedido.");
        }
    }

    public LinkedList<Pedido> listar(String estadoFiltro, Usuario usuario) {
        validarUsuario(usuario);
        Integer idCliente = "Administrador".equals(usuario.getRol()) ? null : usuario.getIdUsuario();
        return dataPedido.getAll(estadoFiltro, idCliente);
    }

    public Pedido buscarPorId(int numero, Usuario usuario) {
        validarUsuario(usuario);
        Pedido pedido = dataPedido.getById(numero);
        if (pedido == null || (!"Administrador".equals(usuario.getRol()) && pedido.getIdCliente() != usuario.getIdUsuario())) {
            throw new SecurityException("Pedido no disponible.");
        }
        return pedido;
    }

	public Pedido crearPedido(LocalDate fechaEntrega, Map<Integer, Integer> cantidadesPorVianda, Usuario usuario) {

		validarFechaEntrega(fechaEntrega);

		validarCliente(usuario);
		Pedido pedido = new Pedido(fechaEntrega);
		pedido.setIdCliente(usuario.getIdUsuario());
		cargarDetalles(pedido, cantidadesPorVianda);

		return dataPedido.setPedido(pedido);
	}

	public Pedido actualizarPedido(int numero, LocalDate fechaEntrega, Map<Integer, Integer> cantidadesPorVianda, Usuario usuario) {

		Pedido pedido = buscarPorId(numero, usuario);

		if (pedido == null) {
			throw new IllegalArgumentException("El pedido no existe.");
		}
		if (!"PENDIENTE_CONFIRMACION".equals(pedido.getEstado())) {
			throw new IllegalArgumentException("Solo se pueden modificar pedidos pendientes de confirmacion.");
		}
		validarFechaEntrega(fechaEntrega);

		pedido.setFechaEntrega(fechaEntrega);
		cargarDetalles(pedido, cantidadesPorVianda);

		dataPedido.update(pedido);
		return pedido;
	}

	public void cancelarPedido(int numero, Usuario usuario) {
		buscarPorId(numero, usuario);
		dataPedido.cancelar(numero);
	}

	public void confirmarPedido(int numero, Usuario usuario) {
		Pedido pedido = buscarPorId(numero, usuario);
		validarFechaEntrega(pedido.getFechaEntrega());
		dataPedido.confirmar(numero);
	}

	private void validarFechaEntrega(LocalDate fechaEntrega) {
		if (fechaEntrega == null) {
			throw new IllegalArgumentException("La fecha de entrega es obligatoria.");
		}
		
		if (fechaEntrega.isBefore(LocalDate.now().plusDays(1))) {
			throw new IllegalArgumentException("La fecha de entrega debe ser a partir de mañana.");
		}
	}

	private void cargarDetalles(Pedido pedido, Map<Integer, Integer> cantidadesPorVianda) {

		if (cantidadesPorVianda == null) {
			throw new IllegalArgumentException("Debe seleccionar al menos una vianda con cantidad mayor a 0.");
		}

        Map<Integer, DetallePedido> anteriores = new HashMap<>();
        for (DetallePedido detalle : pedido.getDetalles()) {
            anteriores.put(detalle.getVianda().getIdVianda(), detalle);
        }
        Map<Integer, Integer> cantidades = new HashMap<>(cantidadesPorVianda);
        // Un formulario viejo puede omitir una vianda que acaba de desactivarse.
        for (DetallePedido anterior : anteriores.values()) {
            if (!anterior.getVianda().isActiva()) {
                cantidades.putIfAbsent(anterior.getVianda().getIdVianda(), anterior.getCantidad());
            }
        }
        pedido.setDetalles(new LinkedList<>());
        for (Map.Entry<Integer, Integer> entry : cantidades.entrySet()) {
			int idVianda = entry.getKey();
			int cantidad = entry.getValue();

			if (cantidad < 0) {
				throw new IllegalArgumentException("La cantidad no puede ser negativa.");
			}
			if (cantidad == 0) {
				continue;
			}
			if (cantidad > CANTIDAD_MAXIMA_POR_VIANDA) {
				throw new IllegalArgumentException(
						"La cantidad maxima por vianda es " + CANTIDAD_MAXIMA_POR_VIANDA + " unidades.");
			}

			Vianda vianda = viandaService.buscarPorId(idVianda);
			if (vianda == null) {
				throw new IllegalArgumentException("Una de las viandas seleccionadas no existe.");
			}
			DetallePedido anterior = anteriores.get(idVianda);
			if (!vianda.isActiva() && (anterior == null || cantidad > anterior.getCantidad())) {
				throw new IllegalArgumentException(
						"La vianda \"" + vianda.getNombre() + "\" no esta disponible para pedidos.");
			}

			DetallePedido detalle = new DetallePedido(vianda, cantidad);
            if (anterior != null) {
                detalle.setPrecioUnitario(anterior.getPrecioUnitario());
            }
            pedido.getDetalles().add(detalle);
		}

		if (pedido.getDetalles().isEmpty()) {
			throw new IllegalArgumentException("Debe seleccionar al menos una vianda con cantidad mayor a 0.");
		}
	}

}