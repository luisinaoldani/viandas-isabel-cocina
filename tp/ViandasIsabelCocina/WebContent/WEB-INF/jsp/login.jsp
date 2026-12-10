<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="es"><head><meta charset="UTF-8"><title>Iniciar sesión</title>
<meta name="viewport" content="width=device-width, initial-scale=1">
<jsp:include page="/WEB-INF/jsp/estilos.jsp" />
</head>
<body class="login-page">
<main class="login-card">
<div class="brand">Viandas Isabel Cocina</div>
<h1>Iniciar sesión</h1>
<% if (request.getAttribute("error") != null) { %>
<p class="alert alert-danger" role="alert"><%= util.Html.esc(request.getAttribute("error")) %></p>
<% } %>
<form action="<%= request.getContextPath() %>/login" method="post">
    <label class="form-label" for="email">Email</label>
<input class="form-control" id="email" type="email" name="email" required autocomplete="username">
    <label class="form-label" for="password">Contraseña</label>
<input class="form-control" id="password" type="password" name="password" required autocomplete="current-password">
    <button class="btn btn-primary" type="submit">Ingresar</button>
</form>
</main>
</body></html>
