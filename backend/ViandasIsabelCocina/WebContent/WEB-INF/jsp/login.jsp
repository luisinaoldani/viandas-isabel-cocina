<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="es"><head><meta charset="UTF-8"><title>Iniciar sesión</title></head>
<body>
<h1>Viandas Isabel Cocina</h1>
<% if (request.getAttribute("error") != null) { %>
<p role="alert"><%= request.getAttribute("error") %></p>
<% } %>
<form action="<%= request.getContextPath() %>/login" method="post">
    <p><label>Email <input type="email" name="email" required autocomplete="username"></label></p>
    <p><label>Contraseña <input type="password" name="password" required autocomplete="current-password"></label></p>
    <button type="submit">Ingresar</button>
</form>
</body></html>
