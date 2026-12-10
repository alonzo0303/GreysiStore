package com.greysistore.catalogo;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.UUID;

import javax.imageio.ImageIO;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * Guarda las fotos que se suben desde el panel en la carpeta data/imagenes.
 * JPG y PNG se achican a 1280 px de ancho como máximo y se guardan como JPG;
 * WEBP se guarda tal cual.
 */
@Service
public class FotosService {

    public static final long MAXIMO_BYTES = 5 * 1024 * 1024;
    private static final int ANCHO_MAXIMO = 1280;

    private final Path carpeta;

    public FotosService(@Value("${tienda.carpeta-subidas:./data/imagenes}") String carpeta) {
        this.carpeta = Path.of(carpeta).toAbsolutePath().normalize();
    }

    public Path getCarpeta() {
        return carpeta;
    }

    /** Guarda la foto y devuelve el valor para {@code imagen}: "subida:archivo". */
    public String guardar(MultipartFile archivo, String slug) throws FotoInvalidaException {
        if (archivo == null || archivo.isEmpty()) throw new FotoInvalidaException("Elige una foto.");
        if (archivo.getSize() > MAXIMO_BYTES) throw new FotoInvalidaException("La foto pesa más de 5 MB.");
        try {
            byte[] bytes = archivo.getBytes();
            Files.createDirectories(carpeta);
            String base = slug + "-" + UUID.randomUUID().toString().substring(0, 8);

            if (esWebp(bytes)) {
                Files.write(carpeta.resolve(base + ".webp"), bytes);
                return Producto.PREFIJO_SUBIDA + base + ".webp";
            }
            BufferedImage imagen = ImageIO.read(new ByteArrayInputStream(bytes));
            if (imagen == null) throw new FotoInvalidaException("El archivo no es una foto JPG, PNG o WEBP.");
            Files.write(carpeta.resolve(base + ".jpg"), comoJpg(achicar(imagen)));
            return Producto.PREFIJO_SUBIDA + base + ".jpg";
        } catch (IOException e) {
            throw new FotoInvalidaException("No se pudo guardar la foto. Intenta otra vez.");
        }
    }

    /** Borra una foto subida (no toca las fotos incluidas en la web). */
    public void borrar(String imagen) {
        if (imagen == null || !imagen.startsWith(Producto.PREFIJO_SUBIDA)) return;
        Path archivo = carpeta.resolve(imagen.substring(Producto.PREFIJO_SUBIDA.length())).normalize();
        if (!archivo.startsWith(carpeta)) return;
        try {
            Files.deleteIfExists(archivo);
        } catch (IOException ignorada) {
            // si no se puede borrar, solo queda el archivo sin usar
        }
    }

    private static boolean esWebp(byte[] b) {
        return b.length > 12 && new String(b, 0, 4).equals("RIFF") && new String(b, 8, 4).equals("WEBP");
    }

    private static BufferedImage achicar(BufferedImage original) {
        int ancho = Math.min(ANCHO_MAXIMO, original.getWidth());
        int alto = Math.max(1, Math.round(original.getHeight() * (ancho / (float) original.getWidth())));
        BufferedImage destino = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = destino.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setColor(java.awt.Color.WHITE);
        g.fillRect(0, 0, ancho, alto);
        g.drawImage(original, 0, 0, ancho, alto, null);
        g.dispose();
        return destino;
    }

    private static byte[] comoJpg(BufferedImage imagen) throws IOException {
        var salida = new java.io.ByteArrayOutputStream();
        ImageIO.write(imagen, "jpg", salida);
        return salida.toByteArray();
    }

    /** Un nombre de archivo seguro a partir del nombre del producto. */
    public static String slugDe(String texto) {
        String s = java.text.Normalizer.normalize(texto == null ? "" : texto, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
        return s.isEmpty() ? "producto" : s.substring(0, Math.min(60, s.length()));
    }

    public static class FotoInvalidaException extends Exception {
        public FotoInvalidaException(String mensaje) { super(mensaje); }
    }
}
