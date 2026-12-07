<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<nav aria-label="Menú principal" style="padding: 1rem">
<a href="<%= request.getContextPath() %>/pedido">Pedidos</a>
<% if ("Administrador".equals(((entities.Usuario) session.getAttribute("usuario")).getRol())) { %>
 | <a href="<%= request.getContextPath() %>/administrador">Administradores</a>
 | <a href="<%= request.getContextPath() %>/empresa">Empresas</a>
 | <a href="<%= request.getContextPath() %>/mayorista">Mayoristas</a>
 | <a href="<%= request.getContextPath() %>/vianda">Viandas</a>
 | <a href="<%= request.getContextPath() %>/ingrediente">Ingredientes</a>
 | <a href="<%= request.getContextPath() %>/ingredienteVianda">Ingredientes de viandas</a>
<% } %>
<form action="<%= request.getContextPath() %>/logout" method="post" style="display:inline">
<input type="hidden" name="csrf" value="<%= session.getAttribute("csrf") %>">
<button type="submit">Cerrar sesión</button>
</form>
</nav>
