package servlets;

import data.DataLogin;
import entities.Usuario;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        if (email == null || email.trim().isEmpty() || password == null || password.isEmpty()) {
            request.setAttribute("error", "Complete email y contrasena.");
            doGet(request, response);
            return;
        }
        try {
            Usuario usuario = new DataLogin().autenticar(email.trim(), password);
            if (usuario == null) {
                request.setAttribute("error", "Email o contrasena incorrectos.");
                doGet(request, response);
                return;
            }
            HttpSession anterior = request.getSession(false);
            if (anterior != null) anterior.invalidate();
            HttpSession session = request.getSession(true);
            session.setAttribute("usuario", usuario);
            session.setAttribute("csrf", java.util.UUID.randomUUID().toString());
            session.setMaxInactiveInterval(30 * 60);
            response.sendRedirect(request.getContextPath() + "/pedido");
        } catch (RuntimeException e) {
            log("Error al autenticar", e);
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            request.setAttribute("error", "No se pudo iniciar sesion. Intente nuevamente.");
            doGet(request, response);
        }
    }
}
