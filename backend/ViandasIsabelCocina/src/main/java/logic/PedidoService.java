package logic;

import data.DataPedido;
import entities.Pedido;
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

	public LinkedList<Pedido> listar() {
		return dataPedido.getAll();
	}

	public LinkedList<Pedido> listar(String estadoFiltro) {
		return dataPedido.getAll(estadoFiltro);
	}

	public Pedido buscarPorId(int numero) {
		return dataPedido.getById(numero);
	}

	public Pedido crearPedido(LocalDate fechaEntrega, Map<Integer, Integer> cantidadesPorVianda) {

		validarFechaEntrega(fechaEntrega);

		Pedido pedido = new Pedido(fechaEntrega);
		cargarDetalles(pedido, cantidadesPorVianda);

		return dataPedido.setPedido(pedido);
	}

	public Pedido actualizarPedido(int numero, LocalDate fechaEntrega, Map<Integer, Integer> cantidadesPorVianda) {

		Pedido pedido = dataPedido.getById(numero);

		if (pedido == null) {
			throw new IllegalArgumentException("El pedido no existe.");
		}
		if (!"PENDIENTE_CONFIRMACION".equals(pedido.getEstado())) {
			throw new IllegalArgumentException("Solo se pueden modificar pedidos pendientes de confirmacion.");
		}
		validarFechaEntrega(fechaEntrega);

		pedido.setFechaEntrega(fechaEntrega);
		pedido.setDetalles(new LinkedList<>());
		cargarDetalles(pedido, cantidadesPorVianda);

		dataPedido.update(pedido);
		return pedido;
	}

	public void cancelarPedido(int numero) {
		dataPedido.cancelar(numero);
	}

	public void confirmarPedido(int numero) {
		dataPedido.confirmar(numero);
	}

	private void validarFechaEntrega(LocalDate fechaEntrega) {
		if (fechaEntrega == null) {
			throw new IllegalArgumentException("La fecha de entrega es obligatoria.");
		}
		
		if (fechaEntrega.isBefore(LocalDate.now().plusDays(1))) {
			throw new IllegalArgumentException("El pedido debe realizarse con al menos 24 hs de anticipacion.");
		}
	}

	private void cargarDetalles(Pedido pedido, Map<Integer, Integer> cantidadesPorVianda) {

		if (cantidadesPorVianda == null) {
			throw new IllegalArgumentException("Debe seleccionar al menos una vianda con cantidad mayor a 0.");
		}

		for (Map.Entry<Integer, Integer> entry : cantidadesPorVianda.entrySet()) {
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
			if (!vianda.isActiva()) {
				throw new IllegalArgumentException(
						"La vianda \"" + vianda.getNombre() + "\" no esta disponible para pedidos.");
			}

			pedido.agregarDetalle(vianda, cantidad);
		}

		if (pedido.getDetalles().isEmpty()) {
			throw new IllegalArgumentException("Debe seleccionar al menos una vianda con cantidad mayor a 0.");
		}
	}

}