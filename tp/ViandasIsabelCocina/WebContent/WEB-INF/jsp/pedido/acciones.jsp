<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.Pedido,entities.Usuario,entities.Cliente" %>
<%
Pedido pedidoAcciones = (Pedido) request.getAttribute("pedidoAcciones");
Usuario usuarioAcciones = (Usuario) session.getAttribute("usuario");
boolean adminAcciones = "Administrador".equals(usuarioAcciones.getRol());
boolean propietarioAcciones = usuarioAcciones instanceof Cliente
        && pedidoAcciones.getIdCliente() == usuarioAcciones.getIdUsuario();
String estadoAcciones = pedidoAcciones.getEstado();
%>

<% if (propietarioAcciones && "CARRITO".equals(estadoAcciones)) { %>
<a class="btn btn-sm"
   href="<%= request.getContextPath() %>/pedido?action=edit&numero=<%= util.Html.esc(pedidoAcciones.getNumero()) %>">Editar carrito</a>
<form action="<%= request.getContextPath() %>/PedidoProcesar" method="post">
    <input type="hidden" name="csrf" value="<%= util.Html.esc(session.getAttribute("csrf")) %>">
    <input type="hidden" name="numero" value="<%= util.Html.esc(pedidoAcciones.getNumero()) %>">
    <button class="btn btn-primary btn-sm" name="accion" value="enviar">Enviar pedido</button>
</form>
<% } %>

<% if (adminAcciones && "PENDIENTE_CONFIRMACION".equals(estadoAcciones)) { %>
<form action="<%= request.getContextPath() %>/PedidoProcesar" method="post">
    <input type="hidden" name="csrf" value="<%= util.Html.esc(session.getAttribute("csrf")) %>">
    <input type="hidden" name="numero" value="<%= util.Html.esc(pedidoAcciones.getNumero()) %>">
    <button class="btn btn-primary btn-sm" name="accion" value="confirmar">Confirmar</button>
    <button class="btn btn-danger btn-sm" name="accion" value="rechazar"
            onclick="return confirm('¿Rechazar este pedido?');">Rechazar</button>
</form>
<% } %>

<% if ((propietarioAcciones && ("CARRITO".equals(estadoAcciones)
        || (("PENDIENTE_CONFIRMACION".equals(estadoAcciones) || "CONFIRMADO".equals(estadoAcciones))
            && logic.PedidoService.puedeCancelarCliente(pedidoAcciones))))
        || (adminAcciones && logic.PedidoService.puedeCancelarAdministrador(pedidoAcciones))) { %>
<form action="<%= request.getContextPath() %>/PedidoProcesar" method="post"
      onsubmit="return confirm('¿Cancelar este pedido?');">
    <input type="hidden" name="csrf" value="<%= util.Html.esc(session.getAttribute("csrf")) %>">
    <input type="hidden" name="numero" value="<%= util.Html.esc(pedidoAcciones.getNumero()) %>">
    <button class="btn btn-danger btn-sm" name="accion" value="cancelar"><%= util.Html.esc("CARRITO".equals(estadoAcciones) ? "Descartar carrito" : "Cancelar pedido") %></button>
</form>
<% } %>
