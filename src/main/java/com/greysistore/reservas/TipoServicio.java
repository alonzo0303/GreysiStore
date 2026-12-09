package com.greysistore.reservas;

/** Grupos de servicios del salón. */
public enum TipoServicio {

    UNAS("Uñas", "unas-nail-art"),
    CABELLO("Cabello y laceados", "laceado"),
    ROSTRO("Maquillaje, cejas y pestañas", "maquillaje-social");

    private final String nombre;
    private final String imagen;

    TipoServicio(String nombre, String imagen) {
        this.nombre = nombre;
        this.imagen = imagen;
    }

    public String getNombre() { return nombre; }
    public String getImagen() { return imagen; }
}
