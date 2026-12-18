package cl.duoc.maquinaria.model;

public abstract class Equipo {

    private Cliente cliente;

    private int id;
    private String codigo;
    private String marca;
    private String modelo;
    private String descripcionFalla;
    private EstadoReparacion estado;

    protected Equipo(String marca, String modelo, String descripcionFalla, EstadoReparacion estado) {
        setMarca(marca);
        setModelo(modelo);
        setDescripcionFalla(descripcionFalla);
        setEstado(estado);
    }

    public int getId() {
        return id;
    }

    public Cliente getCliente() { return cliente; }

    public void setCliente(Cliente cliente) {
        if (cliente == null) throw new IllegalArgumentException("Debe asociar un cliente a la reparación.");
        this.cliente = cliente;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código de reparación no puede estar vacío.");
        }
        this.codigo = codigo.trim();
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.isBlank()) {
            throw new IllegalArgumentException("La marca no puede estar vacía.");
        }
        this.marca = marca.trim();
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.isBlank()) {
            throw new IllegalArgumentException("El modelo no puede estar vacío.");
        }
        this.modelo = modelo.trim();
    }

    public String getDescripcionFalla() {
        return descripcionFalla;
    }

    public void setDescripcionFalla(String descripcionFalla) {
        if (descripcionFalla == null || descripcionFalla.isBlank()) {
            throw new IllegalArgumentException("La descripción de la falla no puede estar vacía.");
        }
        this.descripcionFalla = descripcionFalla.trim();
    }

    public EstadoReparacion getEstado() {
        return estado;
    }

    public void setEstado(EstadoReparacion estado) {
        if (estado == null) {
            throw new IllegalArgumentException("Debe indicar el estado de la reparación.");
        }
        this.estado = estado;
    }

    public abstract String getTipo();

    public abstract double calcularCosto();
}
