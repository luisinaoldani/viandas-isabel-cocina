package filters;

import entities.Usuario;
import java.io.IOException;
import java.util.Locale;
import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.*;

@WebFilter("/*")
public class AccesoFilter implements Filter {
    public void init(FilterConfig config) { }
    public void destroy() { }

    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        response.setHeader("Cache-Control", "no-store");
        String ruta = request.getServletPath();
        if ("/login".equals(ruta)) {
            chain.doFilter(request, response);
            return;
        }
        HttpSession session = request.getSession(false);
        Usuario usuario = session == null ? null : (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        if (ruta.isEmpty() || "/".equals(ruta)) {
            response.sendRedirect(request.getContextPath() + "/pedido");
            return;
        }
        String rutaNormalizada = ruta.toLowerCase(Locale.ROOT);
        boolean pedidos = "/pedido".equals(rutaNormalizada) || "/pedidoprocesar".equals(rutaNormalizada);
        boolean administrador = "Administrador".equals(usuario.getRol());
        boolean cliente = "Empresa".equals(usuario.getRol()) || "Mayorista".equals(usuario.getRol());
        if ((!administrador && !cliente) || (!administrador && !pedidos && !"/logout".equals(ruta))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "No tiene permiso para acceder.");
            return;
        }
        if ("POST".equals(request.getMethod())) {
            request.setCharacterEncoding("UTF-8");
            Object token = session.getAttribute("csrf");
            if (token == null || !token.equals(request.getParameter("csrf"))) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Formulario vencido. Recargue la pagina.");
                return;
            }
        }
        chain.doFilter(request, response);
    }
}
