package logic;

import data.DataDetallePedido;
import data.DataIngredienteVianda;
import data.DataVianda;
import entities.IngredienteVianda;
import entities.Vianda;
import java.util.LinkedList;

public class ViandaService {

    /** Unicos tipos de vianda permitidos. */
    public static final String[] TIPOS = {"Vegetariana", "Vegano", "Carne"};

    private DataVianda dataVianda = new DataVianda();
    private DataIngredienteVianda dataIngredienteVianda = new DataIngredienteVianda();
    private DataDetallePedido dataDetallePedido = new DataDetallePedido();

    public LinkedList<Vianda> listar() {
        return dataVianda.getAll();
    }

    public Vianda buscarPorId(int idVianda) {
        return dataVianda.getById(idVianda);
    }

    public void guardar(String id, String nombre, String descripcion, Double precioUnitario, String tipo, boolean activa) {

        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        nombre = nombre.trim();
        if (nombre.length() > 100) {
            throw new IllegalArgumentException("El nombre no puede superar los 100 caracteres.");
        }

        if (tipo == null || tipo.trim().isEmpty()) {
            throw new IllegalArgumentException("El tipo es obligatorio.");
        }
        tipo = tipo.trim();
        if (!java.util.Arrays.asList(TIPOS).contains(tipo)) {
            throw new IllegalArgumentException("El tipo debe ser Vegetariana, Vegano o Carne.");
        }

        if (descripcion == null) {
            descripcion = "";
        }
        descripcion = descripcion.trim();
        if (descripcion.length() > 255) {
            throw new IllegalArgumentException("La descripcion no puede superar los 255 caracteres.");
        }

        if (precioUnitario == null || precioUnitario.isNaN() || precioUnitario.isInfinite() || precioUnitario <= 0) {
            throw new IllegalArgumentException("El precio unitario debe ser un numero mayor a 0.");
        }

        if (id == null || id.isEmpty()) {

            Vianda nueva = new Vianda(nombre, descripcion, precioUnitario, tipo, activa);
            dataVianda.setVianda(nueva);

        } else {

            int idV = Integer.parseInt(id);
            Vianda existe = dataVianda.getById(idV);
            if (existe == null) {
                throw new IllegalArgumentException("La vianda no existe.");
            }
            existe.setNombre(nombre);
            existe.setDescripcion(descripcion);
            existe.setPrecioUnitario(precioUnitario);
            existe.setTipo(tipo);
            existe.setActiva(activa);
            dataVianda.updateById(existe);
        }
    }

    public void eliminar(int idVianda) {
        Vianda vianda = dataVianda.getById(idVianda);
        if (vianda == null) {
            throw new IllegalArgumentException("La vianda no existe.");
        }
        if (dataDetallePedido.existeViandaEnPedidos(idVianda)) {
            throw new IllegalArgumentException("No se puede eliminar la vianda porque esta incluida en uno o mas pedidos.");
        }
        dataVianda.deleteById(vianda);
    }

    public Vianda detalle(int idVianda) {
        Vianda vianda = dataVianda.getById(idVianda);
        if (vianda == null) {
            throw new IllegalArgumentException("La vianda no existe.");
        }
        LinkedList<IngredienteVianda> receta = dataIngredienteVianda.getByVianda(idVianda);
        vianda.setReceta(receta);
        return vianda;
    }
}