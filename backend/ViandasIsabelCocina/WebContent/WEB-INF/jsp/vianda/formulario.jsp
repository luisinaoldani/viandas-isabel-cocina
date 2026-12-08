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
  
   <input type="hidden" name="idVianda" value="<%= (via != null) ? via.getIdVianda() : "" %>">
  
  <label class="form-label">Nombre:</label>
    <input type="text" class="form-control" name="nombre" value="<%= (via != null) ? via.getNombre() : "" %>">
    
    <label class="form-label">Descripción:</label>
    <input type="text" class="form-control" name="descripcion" value="<%= (via != null) ? via.getDescripcion() : "" %>">
    
     <label class="form-label">Precio Unitario:</label>
    <input type="text" class="form-control" name="precioUnitario" value="<%= (via != null) ? ("" + via.getPrecioUnitario()) : "" %>">
  
       <label class="form-label">Tipo:</label>
    <input type="text" class="form-control" name="tipo" value="<%= (via != null) ?   via.getTipo() : "" %>">
    
        <label class="form-label">Activa:</label>
<select class="form-control" name="activa">
    <option value="true" <%= (via != null && via.isActiva()) ? "selected" : "" %>>Si</option>
    <option value="false" <%= (via != null && !via.isActiva()) ? "selected" : "" %>>No</option>
</select>

 <button type="submit" class="btn btn-primary">Guardar</button>
 <a href="vianda" class="btn btn-secondary">Cancelar</a>
  <input type="hidden" name="csrf" value="<%= session.getAttribute("csrf") %>">
</form>

</main>
</body>
</html>