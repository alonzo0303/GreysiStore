package com.greysistore.catalogo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.greysistore.reservas.HorarioAtencion;

/**
 * Catálogo de la tienda, guardado en la base de datos. La primera vez se llena con
 * los productos de {@link #SEMILLA}; después se manejan desde el panel.
 */
@Service
public class CatalogoService {

    /** Productos iniciales: se guardan solo si la tabla de productos está vacía. */
    static final List<Producto> SEMILLA = List.of(
            new Producto("labial-mate-rojo-lima", "Labial mate Rojo Lima", Categoria.LABIALES, precio("39.90"),
                    "Rojo intenso de acabado mate que no se corre.",
                    "Un rojo clásico con fórmula mate de larga duración. Se desliza suave, no reseca y mantiene el color hasta 8 horas. El estuche dorado entra en cualquier cartera.",
                    List.of("Acabado mate aterciopelado", "Hasta 8 horas de duración", "Con vitamina E", "3,5 g"),
                    List.of(new Tono("Rojo Lima", "#B3202E"), new Tono("Vino", "#6E1A2B"), new Tono("Coral", "#E0574F")),
                    "labial-rojo-lima", "Labial rojo en estuche dorado", false, true),
            new Producto("labial-cremoso-nude-canela", "Labial cremoso Nude Canela", Categoria.LABIALES, precio("34.90"),
                    "Nude cálido para el día a día.",
                    "Un nude con base canela que favorece a pieles trigueñas y morenas. Textura cremosa con un brillo leve, ideal para la oficina o la universidad.",
                    List.of("Acabado cremoso satinado", "Hidrata mientras lo usas", "3,5 g"),
                    List.of(new Tono("Canela", "#B98366"), new Tono("Arena", "#C9A188"), new Tono("Cacao", "#7B4B3A")),
                    "labial-nude-canela", "Mano sosteniendo un labial nude", true, true),
            new Producto("base-liquida-cobertura-media", "Base líquida cobertura media", Categoria.BASES, precio("59.90"),
                    "Cobertura modulable con acabado natural.",
                    "Base ligera de cobertura media que se puede construir por capas. Unifica el tono sin marcar líneas de expresión. Con protección SPF 15.",
                    List.of("Cobertura media modulable", "Acabado natural", "SPF 15", "30 ml"),
                    List.of(new Tono("Marfil", "#F1D3B8"), new Tono("Beige", "#E3B994"), new Tono("Miel", "#C79067"), new Tono("Canela", "#A46E4C")),
                    "base-liquida", "Muestra de base líquida sobre la piel", false, true),
            new Producto("esponja-difuminadora", "Esponja difuminadora", Categoria.BASES, precio("19.90"),
                    "Para aplicar base y corrector sin marcas.",
                    "Esponja de látex libre de forma de gota. Úsala húmeda para un acabado natural o seca para más cobertura. Lávala con jabón neutro después de cada uso.",
                    List.of("Sin látex", "Se usa húmeda o seca", "Lavable y reutilizable"),
                    List.of(),
                    "esponja-difuminadora", "Esponja de maquillaje color durazno", false, false),
            new Producto("borlas-para-polvo", "Borlas para polvo (x2)", Categoria.BASES, precio("17.90"),
                    "Dos borlas suaves para sellar el maquillaje.",
                    "Par de borlas de terciopelo, una grande para sellar todo el rostro y una pequeña para retoques durante el día.",
                    List.of("Incluye 2 tamaños", "Cinta para sujetarla", "Lavables"),
                    List.of(),
                    "borlas-polvo", "Dos borlas blancas para polvo", false, false),
            new Producto("paleta-25-tonos", "Paleta de sombras 25 tonos", Categoria.SOMBRAS, precio("89.90"),
                    "Mates y metálicos de colores vivos.",
                    "Veinticinco sombras muy pigmentadas, entre mates, satinadas y metálicas. Combina tonos neutros con colores vivos para looks de día y de fiesta.",
                    List.of("25 tonos", "Mates, satinados y metálicos", "Espejo incluido"),
                    List.of(),
                    "paleta-25-tonos", "Paleta de 25 sombras de colores", true, true),
            new Producto("paleta-tierra-dorada", "Paleta Tierra Dorada", Categoria.SOMBRAS, precio("69.90"),
                    "Tonos tierra y dorados para todos los días.",
                    "Treinta y cinco tonos cálidos: marrones, cobres y dorados que funcionan solos o combinados. La paleta más pedida para maquillaje de día.",
                    List.of("35 tonos cálidos", "Alta pigmentación", "Estuche rosa dorado"),
                    List.of(),
                    "paleta-tierra-dorada", "Paleta de sombras en tonos tierra con pinceles", false, true),
            new Producto("paleta-terracota", "Paleta Terracota + 4 pinceles", Categoria.SOMBRAS, precio("99.90"),
                    "Paleta cálida con su set de pinceles.",
                    "La paleta de tonos terracota acompañada de cuatro pinceles para ojos: difuminar, aplicar, cuencas y detalles.",
                    List.of("35 tonos", "4 pinceles para ojos", "Ideal para regalo"),
                    List.of(),
                    "paleta-terracota", "Paleta de sombras con cuatro pinceles de ojos", false, false),
            new Producto("mascara-de-pestanas", "Máscara de pestañas volumen", Categoria.SOMBRAS, precio("32.90"),
                    "Más volumen sin grumos.",
                    "Cepillo de fibras que separa y da volumen desde la raíz. Fórmula resistente al agua que se retira con desmaquillante bifásico.",
                    List.of("Resistente al agua", "Cepillo de fibras", "Color negro intenso", "9 ml"),
                    List.of(),
                    "mascara-pestanas", "Máscara de pestañas con su cepillo", false, false),
            new Producto("delineador-con-brillo", "Delineador con brillo", Categoria.SOMBRAS, precio("24.90"),
                    "Un toque de brillo en la línea del ojo.",
                    "Delineador líquido con partículas de brillo fino. Punta precisa para una línea delgada o un delineado gráfico.",
                    List.of("Punta precisa", "Secado rápido"),
                    List.of(new Tono("Verde oliva", "#6B7A3A"), new Tono("Dorado", "#C8A24A"), new Tono("Bronce", "#8C5A2B")),
                    "delineador-brillo", "Ojo maquillado con delineador verde brillante", true, false),
            new Producto("crema-hidratante-facial", "Crema hidratante facial", Categoria.SKINCARE, precio("49.90"),
                    "Hidratación ligera para antes del maquillaje.",
                    "Crema de textura gel con ácido hialurónico. Se absorbe rápido, no deja la piel grasosa y prepara el rostro para que la base dure más.",
                    List.of("Con ácido hialurónico", "Textura gel ligera", "Para todo tipo de piel", "50 ml"),
                    List.of(),
                    "crema-hidratante", "Manos abriendo un frasco de crema", false, true),
            new Producto("kit-rutina-de-noche", "Kit rutina de noche", Categoria.SKINCARE, precio("79.90"),
                    "Parches para ojeras, limpiador y crema de noche.",
                    "Tres pasos para cuidar la piel mientras duermes: gel limpiador, parches para el contorno de ojos y crema nutritiva de noche.",
                    List.of("Gel limpiador 100 ml", "5 pares de parches", "Crema de noche 30 ml"),
                    List.of(),
                    "rutina-noche", "Mujer aplicando parches de skincare frente al espejo", true, true),
            new Producto("set-de-pinceles", "Set de 12 pinceles", Categoria.ACCESORIOS, precio("64.90"),
                    "Pinceles para rostro y ojos con estuche.",
                    "Doce pinceles de cerdas sintéticas suaves: base, polvo, rubor, contorno y ocho para ojos. Vienen en un estuche enrollable.",
                    List.of("12 pinceles", "Cerdas sintéticas", "Estuche enrollable"),
                    List.of(),
                    "set-pinceles", "Pinceles de maquillaje en su estuche", false, true),
            new Producto("esponjas-triangulo", "Esponjas triángulo (x4)", Categoria.ACCESORIOS, precio("9.90"),
                    "Para corrector y retoques.",
                    "Cuatro esponjas en forma de triángulo, perfectas para aplicar corrector en el contorno de ojos y corregir bordes.",
                    List.of("Pack de 4", "Para corrector y base"),
                    List.of(),
                    "esponjas-triangulo", "Cuatro esponjas blancas en forma de triángulo", false, false),
            new Producto("esmalte-glitter-noche", "Esmalte glitter Noche", Categoria.ACCESORIOS, precio("14.90"),
                    "Brillo azul noche para uñas.",
                    "Esmalte con glitter fino en azul noche con destellos verdes. Dos capas bastan para un acabado parejo.",
                    List.of("Secado rápido", "Brillo fino", "10 ml"),
                    List.of(),
                    "esmalte-glitter", "Frasco de esmalte con glitter azul", false, false));

    /** Stock de ejemplo para arrancar; se cambia desde el panel. */
    private static final Map<String, Integer> STOCK_INICIAL = Map.of(
            "labial-mate-rojo-lima", 18, "labial-cremoso-nude-canela", 4, "base-liquida-cobertura-media", 9,
            "paleta-25-tonos", 2, "mascara-de-pestanas", 0, "crema-hidratante-facial", 12);

    private final ProductoRepository repo;

    public CatalogoService(ProductoRepository repo) {
        this.repo = repo;
    }

    private static BigDecimal precio(String valor) {
        return new BigDecimal(valor);
    }

    @Transactional
    public void sembrarSiEstaVacio() {
        if (repo.count() > 0) return;
        LocalDateTime ahora = LocalDateTime.now(HorarioAtencion.ZONA);
        for (Producto p : SEMILLA) {
            repo.save(ProductoEntidad.desde(p, STOCK_INICIAL.getOrDefault(p.slug(), 10), 5, 20, ahora));
        }
    }

    @Transactional(readOnly = true)
    public List<Producto> todos() {
        return repo.findByActivoTrueOrderByIdAsc().stream().map(ProductoEntidad::aProducto).toList();
    }

    public List<Producto> porCategoria(Categoria categoria) {
        return todos().stream().filter(p -> p.categoria() == categoria).toList();
    }

    public List<Producto> destacados() {
        return todos().stream().filter(Producto::destacado).toList();
    }

    @Transactional(readOnly = true)
    public Optional<Producto> buscar(String slug) {
        if (slug == null) return Optional.empty();
        return repo.findBySlugAndActivoTrue(slug).map(ProductoEntidad::aProducto);
    }

    public List<Producto> relacionados(Producto producto, int cantidad) {
        return todos().stream()
                .filter(p -> p.categoria() == producto.categoria() && !p.slug().equals(producto.slug()))
                .limit(cantidad)
                .toList();
    }

    public long contar(Categoria categoria) {
        return porCategoria(categoria).size();
    }
}
