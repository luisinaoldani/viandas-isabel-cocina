package servlets;

import logic.ViandaService;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(value = {"/ViandaProcesar", "/viandaprocesar", "/VIANDAPROCESAR", "/viandaProcesar", "/Viandaprocesar"})
public class ViandaProcesar extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private ViandaService service = new ViandaService();

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        String accion = request.getParameter("accion");

        try {

            if (accion != null && accion.equals("eliminar")) {

                int id = Integer.parseInt(request.getParameter("idVianda"));
                service.eliminar(id);

            } else {

                String id = request.getParameter("idVianda");
                String nombre = request.getParameter("nombre");
                String descripcion = request.getParameter("descripcion");
                String precioUnitarioTexto = request.getParameter("precioUnitario");
                if (precioUnitarioTexto == null || precioUnitarioTexto.trim().isEmpty()) {
                    throw new IllegalArgumentException("El precio unitario es obligatorio.");
                }
                Double precioUnitario;
                try {
                    precioUnitario = Double.parseDouble(precioUnitarioTexto.trim().replace(",", "."));
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("El precio unitario debe ser un numero valido.");
                }
                String tipo = request.getParameter("tipo");
                boolean activa = Boolean.parseBoolean(request.getParameter("activa"));

                service.guardar(id, nombre, descripcion, precioUnitario, tipo, activa);
            }

            response.sendRedirect("vianda");

        } catch (RuntimeException e) {

            response.sendRedirect("vianda?error=" + encodar(e.getMessage()));
        }
    }

    private String encodar(String mensaje) {
        try {
            return URLEncoder.encode(mensaje, StandardCharsets.UTF_8.toString());
        } catch (UnsupportedEncodingException e) {
            return "Ocurrio un error inesperado.";
        }
    }
}