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
        if (estadoFiltro != null && !estadoFiltro.isEmpty()
                && !java.util.Arrays.asList("CARRITO", "PENDIENTE_CONFIRMACION", "CONFIRMADO", "RECHAZADO", "CANCELADO").contains(estadoFiltro)) {
            throw new IllegalArgumentException("El estado seleccionado no es valido.");
        }
        return dataPedido.getAll(estadoFiltro, idCliente);
    }

    public Pedido buscarCarrito(Usuario usuario) {
        validarCliente(usuario);
        LinkedList<Pedido> carritos = dataPedido.getAll("CARRITO", usuario.getIdUsuario());
        return carritos.isEmpty() ? null : buscarPorId(carritos.getFirst().getNumero(), usuario);
    }

    public Pedido buscarPorId(int numero, Usuario usuario) {
        validarUsuario(usuario);
        Pedido pedido = dataPedido.getById(numero);
        if (pedido == null || ("Administrador".equals(usuario.getRol()) && "CARRITO".equals(pedido.getEstado()))
                || (!"Administrador".equals(usuario.getRol()) && pedido.getIdCliente() != usuario.getIdUsuario())) {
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

		validarEdicionCarrito(pedido, usuario);
		validarFechaEntrega(fechaEntrega);

		pedido.setFechaEntrega(fechaEntrega);
		cargarDetalles(pedido, cantidadesPorVianda);

		dataPedido.update(pedido);
		return pedido;
	}

	public void cancelarPedido(int numero, Usuario usuario) {
		Pedido pedido = buscarPorId(numero, usuario);
        if ("Administrador".equals(usuario.getRol()) && !puedeCancelarAdministrador(pedido)) {
            throw new IllegalArgumentException("Solo podes cancelar pedidos confirmados hasta el dia de entrega inclusive.");
        }
		if (!"Administrador".equals(usuario.getRol()) && !puedeCancelarCliente(pedido)) {
			throw new IllegalArgumentException("No podes cancelar el pedido el dia de la entrega ni despues de entregado.");
		}
		dataPedido.cancelar(numero, "Administrador".equals(usuario.getRol()));
	}

    public static boolean puedeCancelarAdministrador(Pedido pedido) {
        return "CONFIRMADO".equals(pedido.getEstado()) && pedido.getFechaEntrega() != null
                && !pedido.getFechaEntrega().isBefore(LocalDate.now());
    }

	/**
	 * Un cliente no puede cancelar un pedido el dia de la entrega ni despues (ya entregado).
	 * El carrito se puede descartar siempre.
	 */
	public static boolean puedeCancelarCliente(Pedido pedido) {
		if ("CARRITO".equals(pedido.getEstado())) {
			return true;
		}
		return pedido.getFechaEntrega() != null && pedido.getFechaEntrega().isAfter(LocalDate.now());
	}

	public void confirmarPedido(int numero, Usuario usuario) {
        validarAdministrador(usuario);
		Pedido pedido = buscarPorId(numero, usuario);
		validarFechaEntrega(pedido.getFechaEntrega());
		dataPedido.confirmar(numero);
	}

    public void validarEdicionCarrito(Pedido pedido, Usuario usuario) {
        validarCliente(usuario);
        if (pedido.getIdCliente() != usuario.getIdUsuario()) {
            throw new SecurityException("Este carrito no pertenece al usuario.");
        }
        if (!"CARRITO".equals(pedido.getEstado())) {
            throw new IllegalArgumentException("Solo se puede editar un carrito antes de enviarlo.");
        }
    }

    private void validarAdministrador(Usuario usuario) {
        validarUsuario(usuario);
        if (!"Administrador".equals(usuario.getRol())) {
            throw new SecurityException("Solo el administrador puede confirmar o rechazar pedidos.");
        }
    }

    public void enviarPedido(int numero, Usuario usuario) {
        Pedido pedido = buscarPorId(numero, usuario);
        validarEdicionCarrito(pedido, usuario);
        validarFechaEntrega(pedido.getFechaEntrega());
        dataPedido.enviar(numero);
    }

    public void rechazarPedido(int numero, Usuario usuario) {
        validarAdministrador(usuario);
        buscarPorId(numero, usuario);
        dataPedido.rechazar(numero);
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