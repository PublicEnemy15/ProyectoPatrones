package Coolbox.demo.productos.logica;


public class ModeloDeCategorias {

    public int getCategoriaId() {
        return categoriaId;
    }

    public void setCategoriaId(int categoriaId) {
        this.categoriaId = categoriaId;
    }

    public String getNombreCategoria() {
        return categoriaNombre;
    }

    public void setNombreCategoria(String categoriaNombre) {
        this.categoriaNombre = categoriaNombre;
    }

    public ModeloDeCategorias(int categoriaId, String categoriaNombre) {
        this.categoriaId = categoriaId;
        this.categoriaNombre = categoriaNombre;
    }

    public ModeloDeCategorias() {
    }

    private int categoriaId;
    private String categoriaNombre;

    @Override
    public String toString() {
        return categoriaNombre;
    }
}
