<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.LinkedList" %>
<%@ page import="entities.Pedido" %>

<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Pedidos</title>
<jsp:include page="/WEB-INF/jsp/estilos.jsp" />
</head>
<body>
<jsp:include page="/WEB-INF/jsp/menu.jsp" />
<main class="page">
<h1>Pedidos</h1>

<div class="container mt-4">

<% LinkedList<Pedido> listaPedidos = (LinkedList<Pedido>) request.getAttribute("listaPedidos"); %>
<% String estadoFiltro = (String) request.getAttribute("estadoFiltro"); %>
<% String error = (String) request.getAttribute("error"); %>
<% if (error != null) { %>
    <div class="alert alert-danger" role="alert"><%= util.Html.esc(error) %></div>
<% } %>

<% if (session.getAttribute("usuario") instanceof entities.Cliente) { %>
<a href="pedido?action=carrito" class="btn btn-primary mb-3">Ir al carrito</a>
<% } %>

<form action="pedido" method="get" class="mb-3">
<label for="estadoFiltro" class="form-label">Estado</label>
<select name="estado" id="estadoFiltro" class="form-control">
    <option value="">Todos</option>
    <% String[][] estados = {{"PENDIENTE_CONFIRMACION", "Pendiente"}, {"CONFIRMADO", "Confirmado"}, {"RECHAZADO", "Rechazado"}, {"CANCELADO", "Cancelado"}};
       for (String[] opcion : estados) {
           if ("CARRITO".equals(opcion[0]) && !(session.getAttribute("usuario") instanceof entities.Cliente)) continue;
    %>
    <option value="<%= util.Html.esc(opcion[0]) %>" <%= opcion[0].equals(estadoFiltro) ? "selected" : "" %>><%= util.Html.esc(opcion[1]) %></option>
    <% } %>
</select>
<button class="btn" type="submit">Filtrar</button>
</form>

<div class="table-scroll">
<table class="table table-striped">
<tr>
    <th>Numero</th>
    <th>Fecha Realizado</th>
    <th>Fecha Entrega</th>
    <th>Estado</th>
    <th>Acciones</th>
</tr>
<% if (listaPedidos.isEmpty()) { %>
<tr><td colspan="5">No hay pedidos para mostrar.</td></tr>
<% } %>
<% for (Pedido p : listaPedidos) { %>
    <tr>
        <td><%= util.Html.esc(p.getNumero()) %></td>
        <td><%= util.Html.esc(p.getFechaRealizado()) %></td>
        <td><%= util.Html.esc(p.getFechaEntrega()) %></td>
        <td><%= util.Html.esc(p.getEstadoDescripcion()) %></td>
        <td>
            <a href="pedido?action=detalle&numero=<%= util.Html.esc(p.getNumero()) %>" class="btn btn-info btn-sm">Ver detalle</a>

            <% request.setAttribute("pedidoAcciones", p); %>
            <jsp:include page="/WEB-INF/jsp/pedido/acciones.jsp" />
        </td>
    </tr>
<% } %>
</table>
</div>

</div>
</main>
</body>
</html>
