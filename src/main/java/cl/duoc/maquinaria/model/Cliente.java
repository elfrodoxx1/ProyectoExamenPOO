package cl.duoc.maquinaria.model;

public class Cliente {
    private int id;
    private String nombre;
    private String telefono;
    private String correo;

    public Cliente(int id, String nombre, String telefono, String correo) {
        setId(id);
        setNombre(nombre);
        setTelefono(telefono);
        setCorreo(correo);
    }

    public int getId() { return id; }
    public void setId(int id) {
        if (id < 0) throw new IllegalArgumentException("El identificador no puede ser negativo.");
        this.id = id;
    }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) throw new IllegalArgumentException("El nombre del cliente es obligatorio.");
        this.nombre = nombre.trim();
    }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono == null ? "" : telefono.trim(); }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo == null ? "" : correo.trim(); }

    @Override public String toString() {
        return telefono.isBlank() ? nombre : nombre + " · " + telefono;
    }

    @Override public boolean equals(Object objeto) {
        return objeto instanceof Cliente otro && id > 0 && id == otro.id;
    }

    @Override public int hashCode() { return Integer.hashCode(id); }
}
