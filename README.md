# GreysiStore

Tienda web de maquillaje y salón: labiales, bases, sombras, skincare y accesorios, más reserva de citas de uñas, laceados, maquillaje y cejas. Las clientas arman su carrito o eligen servicio, día y hora, y envían el pedido o la cita ya escritos por WhatsApp.

**Stack:** Spring Boot 4 (Java 21) · Thymeleaf · Tailwind CSS v4.

## Cómo verla en tu PC

Necesitas Java 21 (Maven no hace falta: el proyecto trae `mvnw`).

```powershell
.\mvnw.cmd spring-boot:run
```

Abre <http://localhost:8080>. Si el puerto 8080 está ocupado, usa otro:

```powershell
$env:PORT = "8081"; .\mvnw.cmd spring-boot:run
```

## Panel interno (citas, pedidos e inventario)

Los datos se guardan en una base de datos H2 (carpeta `data/`, que no se sube a GitHub). Las fotos que subas desde el panel quedan en `data/imagenes/`.

Entra a <http://localhost:8080/admin/reservas> con el usuario `greysi` y tu clave. No hay enlace al panel en la web: guárdalo en favoritos. Arriba tiene tres pestañas:

- **Citas**: confirmar o cancelar. Solo una cita confirmada (por ejemplo, al recibir el adelanto) ocupa su horario en la web, según la duración del servicio; una pendiente no. El panel no deja confirmar dos citas que se cruzan.
- **Pedidos**: cada pedido hecho desde el carrito descuenta el stock. Márcalo como entregado o cancélalo (las unidades vuelven al inventario).
- **Inventario**: stock de cada producto, cuáles están agotados o bajos y cuántas unidades comprar para llegar al ideal. Desde aquí se agregan productos nuevos con foto, se editan o se sacan de la tienda.

La tienda no deja comprar más de lo que hay en stock: un producto en 0 se muestra como agotado.

Define la clave antes de arrancar:

```powershell
$env:ADMIN_CLAVE = "tu-clave-segura"; .\mvnw.cmd spring-boot:run
```

Si no la defines, al arrancar se genera una clave temporal y se muestra en la consola (busca `ADMIN_CLAVE`).

## Estilos (Tailwind)

El CSS ya compilado está en `src/main/resources/static/css/app.css`, así que la web funciona sin Node. Si cambias clases en las plantillas o en `src/main/tailwind/app.css`, vuelve a compilarlo (necesitas Node):

```powershell
npm install
npm run css:build     # una vez
npm run css:watch     # mientras editas
```

## Dónde cambiar cada cosa

| Qué | Dónde |
|---|---|
| Número de WhatsApp e Instagram | `src/main/resources/application.properties` (`tienda.whatsapp`, `tienda.instagram`) |
| Productos, precios, tonos y descripciones | `src/main/java/com/greysistore/catalogo/CatalogoService.java` |
| Categorías | `src/main/java/com/greysistore/catalogo/Categoria.java` |
| Servicios del salón (uñas, laceados, cejas…), precios y duración | `src/main/java/com/greysistore/reservas/ServiciosService.java` |
| Horario de atención y días cerrados | `src/main/java/com/greysistore/reservas/HorarioAtencion.java` |
| Colores y tipografías | bloque `@theme` en `src/main/tailwind/app.css` |
| Páginas | `src/main/resources/templates/` (`inicio`, `catalogo`, `producto`, `carrito`, `reservas`, `reserva-enviar`, `fragmentos`) |
| Fotos | `src/main/resources/static/img/productos/` (cada foto en 500, 960 y 1280 px, formato `.webp`) |

## Pendiente antes de publicar

- Poner el número real de WhatsApp (ahora es `51900000000`, de prueba) y el enlace de Instagram.
- Reemplazar las fotos: son provisionales de Wikimedia Commons (ver `CREDITOS.md`). Lo ideal: cada producto sobre un fondo liso, con luz de ventana.
- Revisar los servicios del salón, sus precios y duraciones, y el horario (lunes a viernes 9 a 20, sábado 9 a 18, domingo cerrado): son ejemplos.
- Las citas se separan solas en la web; confírmalas o cancélalas en `/admin/reservas`. Si alguien separa una hora y no escribe, cancélala para liberarla.
- Revisar precios, monto de envío gratis (S/ 99, en `Carrito.java`), horario de atención y formas de pago, que son ejemplos.
- Logo: por ahora el nombre va escrito en tipografía; si hay logo, va en `fragmentos.html`.

## Ramas

- `main`: versión aprobada.
- `develop`: cambios en revisión. Todo el trabajo nuevo entra aquí primero.
