<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.Vianda" %>
<%@ page import="entities.Pedido" %>
<%@ page import="entities.DetallePedido" %>
<%@ page import="java.util.LinkedList" %>
<%@ page import="java.util.HashMap" %>
<%@ page import="java.util.Map" %>
<%@ page import="java.time.LocalDate" %>

<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Carrito</title>
<jsp:include page="/WEB-INF/jsp/estilos.jsp" />
</head>
<body>
<jsp:include page="/WEB-INF/jsp/menu.jsp" />
<main class="page">

<div class="container mt-4">

<% LinkedList<Vianda> listaViandas = (LinkedList<Vianda>) request.getAttribute("listaViandas"); %>
<% Pedido pedido = (Pedido) request.getAttribute("pedido"); %>
<% String error = (String) request.getAttribute("error"); %>
<% if (error != null) { %>
    <div class="alert alert-danger" role="alert"><%= util.Html.esc(error) %></div>
<% } %>

<% Map<Integer, Integer> cantidadesActuales = new HashMap<>();
   if (pedido != null) {
       for (DetallePedido d : pedido.getDetalles()) {
           cantidadesActuales.put(d.getVianda().getIdVianda(), d.getCantidad());
       }
   }
%>

<h2>Carrito</h2>
<% if ("1".equals(request.getParameter("guardado"))) { %>
<p class="alert">Carrito guardado. Todavía no enviaste el pedido.</p>
<% } %>

<p>Todas las viandas que elijas forman parte de un mismo pedido. Podés guardar el carrito para continuar después o enviar el pedido al administrador.</p>
<form action="PedidoProcesar" method="post">

<% if (pedido != null) { %>
    <input type="hidden" name="numero" value="<%= util.Html.esc(pedido.getNumero()) %>">
<% } %>

    <div class="mb-3">
        <label class="form-label">Fecha de entrega:</label>
        <input type="date" class="form-control" name="fechaEntrega"
               min="<%= util.Html.esc(LocalDate.now().plusDays(1)) %>"
               value="<%= util.Html.esc(pedido != null ? pedido.getFechaEntrega() : "") %>" required>
    </div>

    <div class="table-scroll">
<table class="table">
        <thead>
            <tr>
                <th>Vianda</th>
                <th>Descripción</th>
                <th>Tipo</th>
                <th>Precio unitario</th>
                <th>Cantidad</th>
            </tr>
        </thead>
        <tbody>
        <% for (Vianda v : listaViandas) {
               Integer cantidadActual = cantidadesActuales.get(v.getIdVianda());
        %>
            <tr>
                <td><%= util.Html.esc(v.getNombre()) %><%= util.Html.esc(v.isActiva() ? "" : " (inactiva: puede reducir o quitar la cantidad)") %></td>
                <td><%= util.Html.esc(v.getDescripcion()) %></td>
                <td><%= util.Html.esc(v.getTipo()) %></td>
                <td><%= util.Html.esc(v.getPrecioUnitario()) %></td>
                <td>
                    <input type="number" min="0" max="1000" step="1" class="form-control"
                           name="cantidad_<%= util.Html.esc(v.getIdVianda()) %>" data-precio="<%= util.Html.esc(v.getPrecioUnitario()) %>"
                           value="<%= util.Html.esc(cantidadActual != null ? cantidadActual : 0) %>">
                </td>
            </tr>
        <% } %>
        </tbody>
    </table>
</div>

    <p><strong>Total: $<span id="totalCarrito">0.00</span></strong></p>
    <button type="submit" class="btn" name="accion" value="guardarCarrito">Guardar carrito</button>
    <button type="submit" class="btn btn-primary" name="accion" value="guardarEnviar">Enviar pedido</button>
    <a href="pedido" class="btn btn-secondary">Ver mis pedidos</a>
<input type="hidden" name="csrf" value="<%= util.Html.esc(session.getAttribute("csrf")) %>">
</form>
</div>
</main>
<script>
(function () {
    var cantidades = document.querySelectorAll('input[data-precio]');
    function actualizarTotal() {
        var total = 0;
        cantidades.forEach(function (campo) {
            total += Math.max(0, Number(campo.value) || 0) * Number(campo.dataset.precio);
        });
        document.getElementById('totalCarrito').textContent = total.toFixed(2);
    }
    cantidades.forEach(function (campo) { campo.addEventListener('input', actualizarTotal); });
    actualizarTotal();
})();
</script>
</body>
</html>

