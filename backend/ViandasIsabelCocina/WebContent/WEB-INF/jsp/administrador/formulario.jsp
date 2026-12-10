<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.Administrador" %>

<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Procesos Administrador</title>
<jsp:include page="/WEB-INF/jsp/estilos.jsp" />
</head>
<body>
<jsp:include page="/WEB-INF/jsp/menu.jsp" />
<main class="page page-form">
<h1>Administrador</h1>

<% Administrador admin = (Administrador) request.getAttribute("administrador"); %>

  <form action="AdministradorProcesar" method="post">

   <input type="hidden" name="idAdministrador" value="<%= util.Html.esc((admin != null) ? admin.getIdUsuario() : "") %>">

  	<label class="form-label">Nombre:</label>
    <input type="text" class="form-control" name="nombre" value="<%= util.Html.esc((admin != null) ? admin.getNombre() : "") %>">

    <label class="form-label">Apellido:</label>
    <input type="text" class="form-control" name="apellido" value="<%= util.Html.esc((admin != null) ? admin.getApellido() : "") %>">

    <label class="form-label">Email:</label>
    <input type="email" class="form-control" name="email" value="<%= util.Html.esc((admin != null) ? admin.getEmail() : "") %>">

    <label class="form-label">Password:</label>
    <input type="password" class="form-control" name="password" <%= admin == null ? "required" : "placeholder=\"Dejar vacío para no cambiar\"" %>>

 <button type="submit" class="btn btn-primary">Guardar</button>
 <a href="administrador" class="btn btn-secondary">Cancelar</a>
  <input type="hidden" name="csrf" value="<%= util.Html.esc(session.getAttribute("csrf")) %>">
</form>

</main>
</body>
</html>
