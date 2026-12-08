package servlets;

import entities.Ingrediente;
import logic.IngredienteService;
import java.io.IOException;
import java.util.LinkedList;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(value = {"/ingrediente", "/INGREDIENTE", "/Ingrediente"})
public class IngredienteServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private IngredienteService service = new IngredienteService();

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        String action = request.getParameter("action");
        String error = request.getParameter("error");

        try {

            if (action == null) {

                LinkedList<Ingrediente> lista = service.listar();
                request.setAttribute("listaIngredientes", lista);
                if (error != null) {
                    request.setAttribute("error", error);
                }
                request.getRequestDispatcher("/WEB-INF/jsp/ingrediente/listar.jsp").forward(request, response);

            } else if (action.equals("new")) {

                request.getRequestDispatcher("/WEB-INF/jsp/ingrediente/formulario.jsp").forward(request, response);

            } else if (action.equals("edit")) {

                int idIngrediente = Integer.parseInt(request.getParameter("idIngrediente"));
                Ingrediente ingrediente = service.buscarPorId(idIngrediente);
                if (ingrediente == null) {
                    throw new IllegalArgumentException("El ingrediente solicitado no existe.");
                }
                request.setAttribute("ingrediente", ingrediente);
                request.getRequestDispatcher("/WEB-INF/jsp/ingrediente/formulario.jsp").forward(request, response);
            }

        } catch (RuntimeException e) {

            request.setAttribute("error", e.getMessage());
            request.setAttribute("listaIngredientes", new LinkedList<Ingrediente>());
            request.getRequestDispatcher("/WEB-INF/jsp/ingrediente/listar.jsp").forward(request, response);
        }
    }
}