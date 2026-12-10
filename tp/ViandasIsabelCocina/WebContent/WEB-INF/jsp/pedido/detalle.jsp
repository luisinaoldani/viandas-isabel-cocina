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

<h2><%= util.Html.esc("CARRITO".equals(pedido.getEstado()) ? "Carrito" : "Pedido N° " + pedido.getNumero()) %></h2>

<div class="table-scroll">
<table class="table">
    <tr>
        <th>Fecha Realizado</th>
        <td><%= util.Html.esc(pedido.getFechaRealizado()) %></td>
    </tr>
    <tr>
        <th>Fecha Entrega</th>
        <td><%= util.Html.esc(pedido.getFechaEntrega()) %></td>
    </tr>
    <tr>
        <th>Fecha Cancelacion</th>
        <td><%= util.Html.esc(pedido.getFechaCancelacion() != null ? pedido.getFechaCancelacion() : "-") %></td>
    </tr>
    <tr>
        <th>Estado</th>
        <td><%= util.Html.esc(pedido.getEstadoDescripcion()) %></td>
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
            <td><%= util.Html.esc(d.getVianda().getNombre()) %></td>
            <td><%= util.Html.esc(d.getCantidad()) %></td>
            <td><%= util.Html.esc(d.getSubtotal()) %></td>
        </tr>
    <% } %>
</table>
</div>

<p><strong>Total: <%= util.Html.esc(pedido.getPrecioTotal()) %></strong></p>

<% if ("CARRITO".equals(pedido.getEstado())) { %>
<p>Tu carrito está guardado. Revisalo y elegí Enviar pedido para solicitar la confirmación del administrador.</p>
<% } else if ("PENDIENTE_CONFIRMACION".equals(pedido.getEstado())) { %>
<p>El pedido fue enviado y está pendiente de la decisión del administrador.</p>
<% } %>
<div class="pedido-acciones">
<% request.setAttribute("pedidoAcciones", pedido); %>
<jsp:include page="/WEB-INF/jsp/pedido/acciones.jsp" />
</div>
<a href="pedido" class="btn btn-secondary">Volver al listado</a>

</div>
</main>
</body>
</html>