<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.Pedido" %>
<%@ page import="entities.DetallePedido" %>

<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Pedido Registrado</title>
<jsp:include page="/WEB-INF/jsp/estilos.jsp" />
</head>
<body>
<jsp:include page="/WEB-INF/jsp/menu.jsp" />
<main class="page">
<h1>Confirmación del pedido</h1>

<div class="container mt-4">

<% Pedido pedido = (Pedido) request.getAttribute("pedido"); %>

<div class="alert alert-success">
    Pedido N° <%= pedido.getNumero() %> registrado con éxito. Queda pendiente de confirmación.
</div>

<p>Fecha de entrega: <%= pedido.getFechaEntrega() %></p>
<p>Estado: <%= pedido.getEstado() %></p>

<div class="table-scroll">
<table class="table">
    <thead>
        <tr>
            <th>Vianda</th>
            <th>Cantidad</th>
            <th>Subtotal</th>
        </tr>
    </thead>
    <tbody>
    <% for (DetallePedido d : pedido.getDetalles()) { %>
        <tr>
            <td><%= d.getVianda().getNombre() %></td>
            <td><%= d.getCantidad() %></td>
            <td><%= d.getSubtotal() %></td>
        </tr>
    <% } %>
    </tbody>
</table>
</div>

<p><strong>Total: <%= pedido.getPrecioTotal() %></strong></p>

<% if ("PENDIENTE_CONFIRMACION".equals(pedido.getEstado())) { %>
    <form action="PedidoProcesar" method="post" style="display:inline">
        <input type="hidden" name="accion" value="confirmar">
        <input type="hidden" name="numero" value="<%= pedido.getNumero() %>">
        <button type="submit" class="btn btn-success">Confirmar pedido</button>
    <input type="hidden" name="csrf" value="<%= session.getAttribute("csrf") %>">
</form>
<% } %>
<a href="pedido" class="btn btn-secondary">Volver al listado</a>

</div>
</main>
</body>
</html>

