<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.Empresa" %>

<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Procesos Empresa</title>
<jsp:include page="/WEB-INF/jsp/estilos.jsp" />
</head>
<body>
<jsp:include page="/WEB-INF/jsp/menu.jsp" />
<main class="page page-form">
<h1>Empresa</h1>

<% Empresa empresa = (Empresa) request.getAttribute("empresa"); %>

  <form action="EmpresaProcesar" method="post">

   <input type="hidden" name="idUsuario" value="<%= util.Html.esc((empresa != null) ? empresa.getIdUsuario() : "") %>">

  <label class="form-label">Nombre:</label>
    <input type="text" class="form-control" name="nombre" value="<%= util.Html.esc((empresa != null) ? empresa.getNombre() : "") %>">

    <label class="form-label">Apellido:</label>
    <input type="text" class="form-control" name="apellido" value="<%= util.Html.esc((empresa != null) ? empresa.getApellido() : "") %>">

     <label class="form-label">Email:</label>
    <input type="email" class="form-control" name="email" value="<%= util.Html.esc((empresa != null) ? empresa.getEmail() : "") %>">

     <label class="form-label">Password:</label>
    <input type="password" class="form-control" name="password" <%= empresa == null ? "required" : "placeholder=\"Dejar vacío para no cambiar\"" %>>

     <label class="form-label">Cuit:</label>
    <input type="text" class="form-control" name="cuit" value="<%= util.Html.esc((empresa != null) ? empresa.getCuit() : "") %>">

     <label class="form-label">Nombre del negocio:</label>
    <input type="text" class="form-control" name="nombreNegocio" value="<%= util.Html.esc((empresa != null) ? empresa.getNombreNegocio() : "") %>">

     <label class="form-label">Telefono:</label>
    <input type="text" class="form-control" name="telefono" value="<%= util.Html.esc((empresa != null) ? empresa.getTelefono() : "") %>">

     <label class="form-label">Domicilio:</label>
    <input type="text" class="form-control" name="domicilio" value="<%= util.Html.esc((empresa != null) ? empresa.getDomicilio() : "") %>">

     <label class="form-label">Día de pedido semanal:</label>
    <select class="form-control" name="diaPedidoSemanal">
        <% String[] dias = {"Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo"}; %>
        <% for (String dia : dias) { %>
            <option value="<%= util.Html.esc(dia) %>" <%= (empresa != null && dia.equals(empresa.getDiaPedidoSemanal())) ? "selected" : "" %>><%= util.Html.esc(dia) %></option>
        <% } %>
    </select>

     <label class="form-label">Cantidad de empleados:</label>
    <input type="number" min="0" class="form-control" name="cantEmpleados" value="<%= util.Html.esc((empresa != null) ? "" + empresa.getCantEmpleados() : "") %>">

 <button type="submit" class="btn btn-primary">Guardar</button>
 <a href="empresa" class="btn btn-secondary">Cancelar</a>
  <input type="hidden" name="csrf" value="<%= util.Html.esc(session.getAttribute("csrf")) %>">
</form>

</main>
</body>
</html>
