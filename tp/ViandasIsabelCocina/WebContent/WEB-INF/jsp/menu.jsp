<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<header class="site-header">
<div class="header-inner">
<a class="brand" href="<%= request.getContextPath() %>/pedido">Viandas Isabel Cocina</a>
<nav class="site-nav" aria-label="Menú principal">
<a href="<%= request.getContextPath() %>/pedido">Pedidos</a>
<% if (session.getAttribute("usuario") instanceof entities.Cliente) { %>
<a href="<%= request.getContextPath() %>/pedido?action=carrito">Carrito</a>
<% } %>
<% if ("Administrador".equals(((entities.Usuario) session.getAttribute("usuario")).getRol())) { %>
 <a href="<%= request.getContextPath() %>/administrador">Administradores</a>
 <a href="<%= request.getContextPath() %>/empresa">Empresas</a>
 <a href="<%= request.getContextPath() %>/mayorista">Mayoristas</a>
 <a href="<%= request.getContextPath() %>/vianda">Viandas</a>
 <a href="<%= request.getContextPath() %>/ingrediente">Ingredientes</a>
 <a href="<%= request.getContextPath() %>/ingredienteVianda">Ingredientes de viandas</a>
<% } %>
<form action="<%= request.getContextPath() %>/logout" method="post" style="display:inline">
<input type="hidden" name="csrf" value="<%= util.Html.esc(session.getAttribute("csrf")) %>">
<button class="btn" type="submit">Cerrar sesión</button>
</form>
</nav>
</div>
</header>
