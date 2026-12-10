package servlets;

import entities.Pedido;
import entities.Vianda;
import logic.PedidoService;
import java.io.IOException;
import java.util.LinkedList;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(value = {"/Pedido", "/PEDIDO", "/pedido"})
public class PedidoServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;
	private PedidoService service = new PedidoService();

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

		entities.Usuario usuario = (entities.Usuario) request.getSession(false).getAttribute("usuario");
		String action = request.getParameter("action");
		String error = request.getParameter("error");
		String estadoFiltro = request.getParameter("estado");

		try {

			if ("carrito".equals(action) || "new".equals(action) || (action == null && "CARRITO".equals(estadoFiltro))) {
                service.validarCliente(usuario);
                Pedido carrito = service.buscarCarrito(usuario);
                request.setAttribute("pedido", carrito);
                request.setAttribute("listaViandas", carrito == null ? service.listarViandasActivas() : service.listarViandasParaEditar(carrito));
                request.setAttribute("error", error);
                request.getRequestDispatcher("/WEB-INF/jsp/pedido/formulario.jsp").forward(request, response);
            } else if (action == null) {

				LinkedList<Pedido> listaPedidos = service.listar(estadoFiltro, usuario);
				request.setAttribute("listaPedidos", listaPedidos);
				request.setAttribute("estadoFiltro", estadoFiltro);
				if (error != null) {
					request.setAttribute("error", error);
				}
				request.getRequestDispatcher("/WEB-INF/jsp/pedido/listar.jsp").forward(request, response);

			} else if (action.equals("new")) {
				service.validarCliente(usuario);

				LinkedList<Vianda> listaViandas = service.listarViandasActivas();
				request.setAttribute("listaViandas", listaViandas);
				if (error != null) {
					request.setAttribute("error", error);
				}
				request.getRequestDispatcher("/WEB-INF/jsp/pedido/formulario.jsp").forward(request, response);

			} else if (action.equals("edit")) {

				int numero = Integer.parseInt(request.getParameter("numero"));
				Pedido pedido = service.buscarPorId(numero, usuario);
				if (pedido == null) {
					throw new IllegalArgumentException("El pedido solicitado no existe.");
				}
				service.validarEdicionCarrito(pedido, usuario);
				LinkedList<Vianda> listaViandas = service.listarViandasParaEditar(pedido);
				request.setAttribute("pedido", pedido);
				request.setAttribute("listaViandas", listaViandas);
				if (error != null) {
					request.setAttribute("error", error);
				}
				request.getRequestDispatcher("/WEB-INF/jsp/pedido/formulario.jsp").forward(request, response);

			} else if (action.equals("confirmacion")) {

				int numero = Integer.parseInt(request.getParameter("numero"));
				Pedido pedido = service.buscarPorId(numero, usuario);
				if (pedido == null) {
					throw new IllegalArgumentException("El pedido solicitado no existe.");
				}
				request.setAttribute("pedido", pedido);
				request.getRequestDispatcher("/WEB-INF/jsp/pedido/detalle.jsp").forward(request, response);

			} else if (action.equals("detalle")) {

				int numero = Integer.parseInt(request.getParameter("numero"));
				Pedido pedido = service.buscarPorId(numero, usuario);
				if (pedido == null) {
					throw new IllegalArgumentException("El pedido solicitado no existe.");
				}
				request.setAttribute("pedido", pedido);
				request.getRequestDispatcher("/WEB-INF/jsp/pedido/detalle.jsp").forward(request, response);

			}

		} catch (SecurityException e) {
			response.sendError(HttpServletResponse.SC_FORBIDDEN, "Pedido no disponible para este usuario.");
			return;
		} catch (RuntimeException e) {

			request.setAttribute("error", e.getMessage());
			request.setAttribute("listaPedidos", new LinkedList<Pedido>());
			request.getRequestDispatcher("/WEB-INF/jsp/pedido/listar.jsp").forward(request, response);
		}
	}
}