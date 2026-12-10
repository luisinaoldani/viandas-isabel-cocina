package servlets;

import logic.IngredienteViandaService;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet({ "/IngredienteViandaProcesar", "/IngredienteViandaprocesar", "/Ingredienteviandaprocesar", "/ingredienteviandaprocesar", "/ingredienteViandaProcesar", "/INGREDIENTEVIANDAPROCESAR", "/IngredienteviandaProcesar" })
public class IngredienteViandaProcesar extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private IngredienteViandaService service = new IngredienteViandaService();

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        String accion = request.getParameter("accion");

        try {

            if (accion != null && accion.equals("eliminar")) {

                int idVianda = Integer.parseInt(request.getParameter("idVianda"));
                int idIngrediente = Integer.parseInt(request.getParameter("idIngrediente"));
                service.eliminar(idIngrediente, idVianda);

            } else {

                int idIngrediente = Integer.parseInt(request.getParameter("idIngrediente"));
                int idVianda = Integer.parseInt(request.getParameter("idVianda"));
                String cantidadTexto = request.getParameter("cantidad");
                if (cantidadTexto == null || cantidadTexto.trim().isEmpty()) {
                    throw new IllegalArgumentException("La cantidad es obligatorio.");
                }
                Double cantidad;
                try {
                    cantidad = Double.parseDouble(cantidadTexto.trim().replace(",", "."));
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("La cantidad debe ser un numero valido.");
                }

                service.guardar(idIngrediente, idVianda, cantidad);
            }

            response.sendRedirect("ingredienteVianda");

        } catch (RuntimeException e) {

            response.sendRedirect("ingredienteVianda?error=" + encodar(e.getMessage()));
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
