<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.Pedido" %>
<%@ page import="entities.DetallePedido" %>

<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Detalle de Pedido</title>
<jsp:include page="/WEB-INF/jsp/estilos.jsp" />
</head>
<body>
<jsp:include page="/WEB-INF/jsp/menu.jsp" />
<main class="page">

<div class="container mt-4">

<% Pedido pedido = (Pedido) request.getAttribute("pedido"); %>

<h2>Pedido N° <%= pedido.getNumero() %></h2>

<div class="table-scroll">
<table class="table">
    <tr>
        <th>Fecha Realizado</th>
        <td><%= pedido.getFechaRealizado() %></td>
    </tr>
    <tr>
        <th>Fecha Entrega</th>
        <td><%= pedido.getFechaEntrega() %></td>
    </tr>
    <tr>
        <th>Fecha Cancelacion</th>
        <td><%= pedido.getFechaCancelacion() != null ? pedido.getFechaCancelacion() : "-" %></td>
    </tr>
    <tr>
        <th>Estado</th>
        <td><%= pedido.getEstado() %></td>
    </tr>
</table>
</div>

<h4 class="mt-4">Detalle</h4>

<div class="table-scroll">
<table class="table table-striped">
    <tr>
        <th>Vianda</th>
        <th>Cantidad</th>
        <th>Subtotal</th>
    </tr>
    <% for (DetallePedido d : pedido.getDetalles()) { %>
        <tr>
            <td><%= d.getVianda().getNombre() %></td>
            <td><%= d.getCantidad() %></td>
            <td><%= d.getSubtotal() %></td>
        </tr>
    <% } %>
</table>
</div>

<p><strong>Total: <%= pedido.getPrecioTotal() %></strong></p>

<% if ("PENDIENTE_CONFIRMACION".equals(pedido.getEstado())) { %>
    <a href="pedido?action=edit&numero=<%= pedido.getNumero() %>" class="btn btn-warning">Editar</a>
<% } %>
<a href="pedido" class="btn btn-secondary">Volver al listado</a>

</div>
</main>
</body>
</html>