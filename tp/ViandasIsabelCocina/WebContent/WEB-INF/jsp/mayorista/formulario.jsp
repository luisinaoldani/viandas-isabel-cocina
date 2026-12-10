<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.Mayorista" %>

<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Procesos Mayorista</title>
<jsp:include page="/WEB-INF/jsp/estilos.jsp" />
</head>
<body>
<jsp:include page="/WEB-INF/jsp/menu.jsp" />
<main class="page page-form">
<h1>Mayorista</h1>

<% Mayorista mayorista = (Mayorista) request.getAttribute("mayorista"); %>

  <form action="MayoristaProcesar" method="post">

   <input type="hidden" name="idUsuario" value="<%= util.Html.esc((mayorista != null) ? mayorista.getIdUsuario() : "") %>">

  <label class="form-label">Nombre:</label>
    <input type="text" class="form-control" name="nombre" value="<%= util.Html.esc((mayorista != null) ? mayorista.getNombre() : "") %>">

    <label class="form-label">Apellido:</label>
    <input type="text" class="form-control" name="apellido" value="<%= util.Html.esc((mayorista != null) ? mayorista.getApellido() : "") %>">

     <label class="form-label">Email:</label>
    <input type="email" class="form-control" name="email" value="<%= util.Html.esc((mayorista != null) ? mayorista.getEmail() : "") %>">

     <label class="form-label">Password:</label>
    <input type="password" class="form-control" name="password" <%= mayorista == null ? "required" : "placeholder=\"Dejar vacío para no cambiar\"" %>>

     <label class="form-label">Cuit:</label>
    <input type="text" class="form-control" name="cuit" value="<%= util.Html.esc((mayorista != null) ? mayorista.getCuit() : "") %>">

     <label class="form-label">Nombre del negocio:</label>
    <input type="text" class="form-control" name="nombreNegocio" value="<%= util.Html.esc((mayorista != null) ? mayorista.getNombreNegocio() : "") %>">

     <label class="form-label">Telefono:</label>
    <input type="text" class="form-control" name="telefono" value="<%= util.Html.esc((mayorista != null) ? mayorista.getTelefono() : "") %>">

     <label class="form-label">Domicilio:</label>
    <input type="text" class="form-control" name="domicilio" value="<%= util.Html.esc((mayorista != null) ? mayorista.getDomicilio() : "") %>">

 <button type="submit" class="btn btn-primary">Guardar</button>
 <a href="mayorista" class="btn btn-secondary">Cancelar</a>
  <input type="hidden" name="csrf" value="<%= util.Html.esc(session.getAttribute("csrf")) %>">
</form>

</main>
</body>
</html>
