package servlets;

import entities.Pedido;
import logic.PedidoService;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(value = {"/PedidoProcesar", "/pedidoprocesar", "/PEDIDOPROCESAR", "/pedidoProcesar"})
public class PedidoProcesar extends HttpServlet {

	private static final long serialVersionUID = 1L;
	private PedidoService service = new PedidoService();

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

		entities.Usuario usuario = (entities.Usuario) request.getSession(false).getAttribute("usuario");
		String accion = request.getParameter("accion");

		try {

            if ("guardarCarrito".equals(accion) || "guardarEnviar".equals(accion)) {
                try {
                    String numeroTexto = request.getParameter("numero");
                    Pedido carrito;
                    if (numeroTexto == null || numeroTexto.isEmpty()) {
                        carrito = service.crearPedido(leerFecha(request), leerCantidades(request), usuario);
                    } else {
                        carrito = service.actualizarPedido(Integer.parseInt(numeroTexto), leerFecha(request), leerCantidades(request), usuario);
                    }
                    if ("guardarEnviar".equals(accion)) {
                        service.enviarPedido(carrito.getNumero(), usuario);
                        response.sendRedirect("pedido?action=detalle&numero=" + carrito.getNumero());
                    } else {
                        response.sendRedirect("pedido?action=carrito&guardado=1");
                    }
                } catch (SecurityException e) {
                    throw e;
                } catch (RuntimeException e) {
                    response.sendRedirect("pedido?action=carrito&error=" + encodar(e.getMessage()));
                }
            } else if ("enviar".equals(accion)) {
                int numero = Integer.parseInt(request.getParameter("numero"));
                service.enviarPedido(numero, usuario);
                response.sendRedirect("pedido?action=detalle&numero=" + numero);
            } else if ("rechazar".equals(accion)) {
                int numero = Integer.parseInt(request.getParameter("numero"));
                service.rechazarPedido(numero, usuario);
                response.sendRedirect("pedido?action=detalle&numero=" + numero);
            } else if (accion != null && accion.equals("cancelar")) {

				int numero = Integer.parseInt(request.getParameter("numero"));
				service.cancelarPedido(numero, usuario);
				response.sendRedirect("pedido");

			} else if (accion != null && accion.equals("confirmar")) {

				int numero = Integer.parseInt(request.getParameter("numero"));
				service.confirmarPedido(numero, usuario);
				response.sendRedirect("pedido");

			} else if (accion != null && accion.equals("actualizar")) {

				int numero = Integer.parseInt(request.getParameter("numero"));

				try {
					LocalDate fechaEntrega = leerFecha(request);
					Map<Integer, Integer> cantidades = leerCantidades(request);

					service.actualizarPedido(numero, fechaEntrega, cantidades, usuario);
					response.sendRedirect("pedido?action=detalle&numero=" + numero);

				} catch (SecurityException e) {
					response.sendError(HttpServletResponse.SC_FORBIDDEN, "Pedido no disponible para este usuario.");
					return;
				} catch (RuntimeException e) {
					response.sendRedirect("pedido?action=edit&numero=" + numero + "&error=" + encodar(e.getMessage()));
				}

			} else if (accion == null || "crear".equals(accion)) {

				try {
					LocalDate fechaEntrega = leerFecha(request);
					Map<Integer, Integer> cantidades = leerCantidades(request);

					Pedido pedido = service.crearPedido(fechaEntrega, cantidades, usuario);
					// Redirect (patron Post-Redirect-Get): si el usuario refresca la pagina no se duplica el pedido
					response.sendRedirect("pedido?action=detalle&numero=" + pedido.getNumero());

				} catch (SecurityException e) {
					response.sendError(HttpServletResponse.SC_FORBIDDEN, "Pedido no disponible para este usuario.");
					return;
				} catch (RuntimeException e) {
					response.sendRedirect("pedido?action=new&error=" + encodar(e.getMessage()));
				}
			} else {
                throw new IllegalArgumentException("Accion de pedido no valida.");
            }

		} catch (SecurityException e) {
			response.sendError(HttpServletResponse.SC_FORBIDDEN, "Pedido no disponible para este usuario.");
			return;
		} catch (RuntimeException e) {

			response.sendRedirect("pedido?error=" + encodar(e.getMessage()));
		}
	}

	private String encodar(String mensaje) {
		try {
			return URLEncoder.encode(mensaje, StandardCharsets.UTF_8.toString());
		} catch (UnsupportedEncodingException e) {
			return "Ocurrio un error inesperado.";
		}
	}

	private LocalDate leerFecha(HttpServletRequest request) {
		String valor = request.getParameter("fechaEntrega");
		if (valor == null || valor.trim().isEmpty()) {
			throw new IllegalArgumentException("La fecha de entrega es obligatoria.");
		}
		try {
			return LocalDate.parse(valor.trim());
		} catch (java.time.format.DateTimeParseException e) {
			throw new IllegalArgumentException("La fecha de entrega no es valida.");
		}
	}

	private Map<Integer, Integer> leerCantidades(HttpServletRequest request) {
		Map<Integer, Integer> cantidades = new HashMap<>();
		for (String nombreParametro : request.getParameterMap().keySet()) {
			if (nombreParametro.startsWith("cantidad_")) {
				String valor = request.getParameter(nombreParametro);
				if (valor != null && !valor.trim().isEmpty()) {
					try {
						int idVianda = Integer.parseInt(nombreParametro.substring("cantidad_".length()));
						int cantidad = Integer.parseInt(valor.trim());
						cantidades.put(idVianda, cantidad);
					} catch (NumberFormatException e) {
						throw new IllegalArgumentException("Las cantidades deben ser numeros enteros.");
					}
				}
			}
		}
		return cantidades;
	}

}