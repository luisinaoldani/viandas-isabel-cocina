<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="entities.Vianda" %>
<%@ page import="java.util.LinkedList" %>

<!DOCTYPE html>
<html lang="es">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Procesos Viandas</title>
<jsp:include page="/WEB-INF/jsp/estilos.jsp" />
</head>
<body>
<jsp:include page="/WEB-INF/jsp/menu.jsp" />
<main class="page page-form">
<h1>Vianda</h1>

<% Vianda via = (Vianda) request.getAttribute("vianda"); %>

  <form action = "ViandaProcesar" method ="post">
  
   <input type="hidden" name="idVianda" value="<%= util.Html.esc((via != null) ? via.getIdVianda() : "") %>">
  
  <label class="form-label">Nombre:</label>
    <input type="text" class="form-control" name="nombre" value="<%= util.Html.esc((via != null) ? via.getNombre() : "") %>">
    
    <label class="form-label">Descripción:</label>
    <input type="text" class="form-control" name="descripcion" value="<%= util.Html.esc((via != null) ? via.getDescripcion() : "") %>">
    
     <label class="form-label">Precio Unitario:</label>
    <input type="text" class="form-control" name="precioUnitario" value="<%= util.Html.esc((via != null) ? ("" + via.getPrecioUnitario()) : "") %>">
  
       <label class="form-label">Tipo:</label>
<select class="form-control" name="tipo" required>
    <option value="">Elegir tipo</option>
<% for (String tipoOpcion : logic.ViandaService.TIPOS) { %>
    <option value="<%= util.Html.esc(tipoOpcion) %>" <%= (via != null && tipoOpcion.equals(via.getTipo())) ? "selected" : "" %>><%= util.Html.esc(tipoOpcion) %></option>
<% } %>
</select>
    
        <label class="form-label">Activa:</label>
<select class="form-control" name="activa">
    <option value="true" <%= (via != null && via.isActiva()) ? "selected" : "" %>>Si</option>
    <option value="false" <%= (via != null && !via.isActiva()) ? "selected" : "" %>>No</option>
</select>

 <button type="submit" class="btn btn-primary">Guardar</button>
 <a href="vianda" class="btn btn-secondary">Cancelar</a>
  <input type="hidden" name="csrf" value="<%= util.Html.esc(session.getAttribute("csrf")) %>">
</form>

</main>
</body>
</html>