package com.greysistore.catalogo;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Formulario del panel para agregar o editar un producto. */
public class ProductoForm {

    @NotBlank(message = "Escribe el nombre.")
    @Size(max = 80, message = "Máximo 80 letras.")
    private String nombre;

    @NotNull(message = "Elige una categoría.")
    private Categoria categoria;

    @NotNull(message = "Escribe el precio.")
    @DecimalMin(value = "0.10", message = "El precio debe ser mayor a 0.")
    @DecimalMax(value = "99999", message = "Precio demasiado alto.")
    private BigDecimal precio;

    @NotBlank(message = "Escribe una frase corta.")
    @Size(max = 160, message = "Máximo 160 letras.")
    private String resumen;

    @NotBlank(message = "Escribe la descripción.")
    @Size(max = 2000, message = "Máximo 2000 letras.")
    private String descripcion;

    @Size(max = 2000, message = "Máximo 2000 letras.")
    private String detalles;

    @Size(max = 1000, message = "Máximo 1000 letras.")
    @Pattern(regexp = "^(\\s*[^|\\n]+\\|\\s*#[0-9a-fA-F]{6}\\s*(\\R|$))*\\s*$",
             message = "Un tono por línea, así: Rojo Lima|#a3172f")
    private String tonos;

    private boolean nuevo;
    private boolean destacado;

    @Min(value = 0, message = "No puede ser negativo.") @Max(100000)
    private int stock;
    @Min(value = 0, message = "No puede ser negativo.") @Max(100000)
    private int minimo = 5;
    @Min(value = 0, message = "No puede ser negativo.") @Max(100000)
    private int ideal = 20;

    public String getNombre() { return nombre; }
    public void setNombre(String v) { nombre = v; }
    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria v) { categoria = v; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal v) { precio = v; }
    public String getResumen() { return resumen; }
    public void setResumen(String v) { resumen = v; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String v) { descripcion = v; }
    public String getDetalles() { return detalles; }
    public void setDetalles(String v) { detalles = v; }
    public String getTonos() { return tonos; }
    public void setTonos(String v) { tonos = v; }
    public boolean isNuevo() { return nuevo; }
    public void setNuevo(boolean v) { nuevo = v; }
    public boolean isDestacado() { return destacado; }
    public void setDestacado(boolean v) { destacado = v; }
    public int getStock() { return stock; }
    public void setStock(int v) { stock = v; }
    public int getMinimo() { return minimo; }
    public void setMinimo(int v) { minimo = v; }
    public int getIdeal() { return ideal; }
    public void setIdeal(int v) { ideal = v; }
}
