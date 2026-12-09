package com.greysistore.catalogo;

/** Un tono o color disponible de un producto, con su muestra en hexadecimal. */
public record Tono(String nombre, String hex) implements java.io.Serializable {}
