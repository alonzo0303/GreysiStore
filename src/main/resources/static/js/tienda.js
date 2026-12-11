// GreysiStore: menú del celular, selector de tono, contador y aviso del carrito.
document.addEventListener("DOMContentLoaded", () => {
  // Menú de pantalla completa en el celular
  const boton = document.querySelector("[data-menu-boton]");
  const menu = document.querySelector("[data-menu]");
  if (boton && menu) {
    const abrir = (abierto) => {
      menu.classList.toggle("hidden", !abierto);
      boton.setAttribute("aria-expanded", String(abierto));
      boton.setAttribute("aria-label", abierto ? "Cerrar menú" : "Abrir menú");
      boton.querySelector("[data-icono-abrir]").classList.toggle("hidden", abierto);
      boton.querySelector("[data-icono-cerrar]").classList.toggle("hidden", !abierto);
      document.body.style.overflow = abierto ? "hidden" : "";
    };
    boton.addEventListener("click", () => abrir(boton.getAttribute("aria-expanded") !== "true"));
    menu.querySelectorAll("a").forEach((a) => a.addEventListener("click", () => abrir(false)));
    document.addEventListener("keydown", (e) => { if (e.key === "Escape") abrir(false); });
  }

  // Nombre del tono elegido en la ficha de producto
  const etiquetaTono = document.querySelector("[data-tono-elegido]");
  document.querySelectorAll("[data-tono]").forEach((radio) =>
    radio.addEventListener("change", () => { if (etiquetaTono) etiquetaTono.textContent = radio.value; })
  );

  // Botones − y + de la cantidad
  document.querySelectorAll("[data-contador]").forEach((caja) => {
    const campo = caja.querySelector("input");
    const cambiar = (paso) => {
      const maximo = parseInt(campo.max, 10) || 20;
      const valor = Math.min(maximo, Math.max(1, (parseInt(campo.value, 10) || 1) + paso));
      campo.value = valor;
    };
    caja.querySelector("[data-menos]").addEventListener("click", () => cambiar(-1));
    caja.querySelector("[data-mas]").addEventListener("click", () => cambiar(1));
  });

  // En el carrito, cambiar la cantidad guarda al instante
  document.querySelectorAll("[data-auto-envio] select").forEach((select) =>
    select.addEventListener("change", () => select.form.submit())
  );

  // Reservas: al cambiar servicio o día se actualizan días, horas y resumen
  // sin recargar, así la página no se mueve ni se borran el nombre y el celular.
  const formReserva = document.querySelector("[data-reserva]");
  if (formReserva) {
    const campoServicio = formReserva.querySelector("#servicio");
    const campoFecha = formReserva.querySelector("#fecha");
    let pedido = 0;

    const actualizarAgenda = async () => {
      const params = new URLSearchParams();
      if (campoServicio.value) params.set("servicio", campoServicio.value);
      if (campoFecha.value) params.set("fecha", campoFecha.value);
      const url = "/reservas?" + params.toString();
      const esteP = ++pedido;
      formReserva.setAttribute("aria-busy", "true");
      try {
        const resp = await fetch(url, { headers: { Accept: "text/html" } });
        if (!resp.ok) throw new Error(resp.status);
        const html = await resp.text();
        if (esteP !== pedido) return; // llegó una respuesta más nueva
        const nuevo = new DOMParser().parseFromString(html, "text/html");
        const y = window.scrollY; // la vista se queda donde está
        ["dias", "aviso-fecha", "horas", "resumen"].forEach((parte) => {
          const actual = formReserva.querySelector(`[data-parte="${parte}"]`);
          const reemplazo = nuevo.querySelector(`[data-parte="${parte}"]`);
          if (actual && reemplazo) actual.replaceWith(reemplazo);
        });
        window.scrollTo({ top: y, behavior: "instant" });
        history.replaceState(null, "", url + "#agenda");
      } catch {
        window.location.href = url + "#agenda"; // si falla, recarga normal
      } finally {
        if (esteP === pedido) formReserva.removeAttribute("aria-busy");
      }
    };

    // Si falta algo, bajar exactamente a ese campo y marcarlo, sin enviar.
    const ponerError = (elemento, contenedor, mensaje) => {
      let aviso = contenedor.querySelector("[data-error]");
      if (!aviso) {
        aviso = document.createElement("p");
        aviso.dataset.error = "";
        aviso.className = "mt-2 text-sm font-semibold text-frambuesa";
        contenedor.append(aviso);
      }
      aviso.textContent = mensaje;
      if (elemento.matches("input, select, textarea")) elemento.setAttribute("aria-invalid", "true");
    };
    const irAlError = (elemento) => {
      elemento.scrollIntoView({ behavior: "smooth", block: "center" });
      const foco = elemento.matches("input, select, textarea") ? elemento : elemento.querySelector("input:not([disabled])");
      foco?.focus({ preventScroll: true });
    };

    formReserva.addEventListener("submit", (e) => {
      formReserva.querySelectorAll("[data-error]").forEach((a) => a.remove());
      formReserva.querySelectorAll('[aria-invalid="true"]').forEach((c) => c.removeAttribute("aria-invalid"));
      const nombre = formReserva.querySelector("#nombre");
      const celular = formReserva.querySelector("#celular");
      const horas = formReserva.querySelector('[data-campo="hora"]');
      const numero = celular.value.replace(/[\s-]/g, "");
      const errores = [];
      if (!campoServicio.value) errores.push([campoServicio, campoServicio.parentElement, "Elige un servicio."]);
      if (!campoFecha.value) errores.push([campoFecha, campoFecha.parentElement, "Elige una fecha."]);
      if (horas && !horas.querySelector("input[name=hora]:checked")) errores.push([horas, horas, "Elige una hora."]);
      if (!nombre.value.trim()) errores.push([nombre, nombre.parentElement, "Escribe tu nombre."]);
      if (!numero) errores.push([celular, celular.parentElement, "Escribe tu celular."]);
      else if (!/^9\d{8}$/.test(numero)) errores.push([celular, celular.parentElement, "Escribe un celular de 9 dígitos que empiece con 9."]);
      if (!errores.length) return;
      e.preventDefault();
      errores.forEach(([el, cont, msg]) => ponerError(el, cont, msg));
      irAlError(errores[0][0]);
    });

    // Al corregir un campo, se quita su aviso.
    formReserva.addEventListener("input", (e) => {
      const cont = e.target.closest('[data-campo="hora"]') || e.target.parentElement;
      cont.querySelector("[data-error]")?.remove();
      e.target.removeAttribute("aria-invalid");
    });

    // Si el servidor devolvió errores (p. ej. la hora se acaba de ocupar), bajar al primero.
    const primerError = formReserva.querySelector("[data-error]");
    if (primerError) {
      const cont = primerError.closest("fieldset, div");
      irAlError(cont.querySelector("input:not([type=hidden]), select, textarea") || cont);
    }

    campoServicio.addEventListener("change", actualizarAgenda);
    campoFecha.addEventListener("change", actualizarAgenda);
    formReserva.addEventListener("click", (e) => {
      const dia = e.target.closest("a[data-fecha]");
      if (!dia) return;
      e.preventDefault();
      campoFecha.value = dia.dataset.fecha;
      actualizarAgenda();
    });
  }

  // Panel: botones que piden confirmación antes de enviar (p. ej. sacar un producto)
  document.addEventListener("submit", (e) => {
    const form = e.target;
    if (form.matches("form[data-confirmar]:not([data-sin-recargar])") && !window.confirm(form.dataset.confirmar)) {
      e.preventDefault();
    }
  });

  // Panel: vista previa de la foto elegida antes de guardar
  const campoFoto = document.querySelector("[data-foto]");
  if (campoFoto) {
    campoFoto.addEventListener("change", () => {
      const archivo = campoFoto.files[0];
      const vista = document.querySelector("[data-vista-foto]");
      if (!archivo || !vista) return;
      vista.src = URL.createObjectURL(archivo);
      vista.classList.remove("hidden");
      document.querySelector("[data-sin-foto]")?.remove();
    });
  }

  // Panel de citas: confirmar o cancelar sin recargar ni volver arriba
  const panel = document.querySelector("[data-panel]");
  if (panel) {
    panel.addEventListener("submit", async (e) => {
      const form = e.target.closest("form[data-sin-recargar]");
      if (!form) return;
      e.preventDefault();
      if (form.dataset.confirmar && !window.confirm(form.dataset.confirmar)) return;
      const boton = form.querySelector("button");
      if (boton) boton.disabled = true;
      try {
        const resp = await fetch(form.action, { method: "POST", body: new FormData(form) });
        if (!resp.ok) throw new Error(resp.status);
        const nuevo = new DOMParser().parseFromString(await resp.text(), "text/html");
        const contenido = nuevo.querySelector("[data-panel]");
        if (!contenido) throw new Error("sin panel");
        const y = window.scrollY;
        panel.replaceChildren(...contenido.childNodes);
        window.scrollTo({ top: y, behavior: "instant" });
      } catch {
        form.submit();
      }
    });
  }

  // Agregar al carrito sin recargar: la página se queda donde está
  const mostrarAviso = (producto) => {
    document.querySelectorAll("[data-aviso]").forEach((a) => a.remove());
    const aviso = document.createElement("div");
    aviso.setAttribute("role", "status");
    aviso.dataset.aviso = "";
    aviso.className = "fixed inset-x-4 bottom-24 z-50 mx-auto flex max-w-md animate-aparecer items-center justify-between gap-4 rounded-2xl bg-tinta px-5 py-4 text-sm text-white shadow-xl sm:bottom-8";
    const texto = document.createElement("p");
    const nombre = document.createElement("span");
    nombre.className = "font-semibold";
    nombre.textContent = producto;
    texto.append(nombre, " se agregó al carrito.");
    const enlace = document.createElement("a");
    enlace.href = "/carrito";
    enlace.className = "shrink-0 font-semibold text-frambuesa-clara underline underline-offset-4";
    enlace.textContent = "Ver carrito";
    aviso.append(texto, enlace);
    document.body.append(aviso);
    ocultarAviso(aviso);
  };

  const mostrarError = (mensaje) => {
    document.querySelectorAll("[data-aviso]").forEach((a) => a.remove());
    const aviso = document.createElement("div");
    aviso.setAttribute("role", "alert");
    aviso.dataset.aviso = "";
    aviso.className = "fixed inset-x-4 bottom-24 z-50 mx-auto flex max-w-md animate-aparecer items-center gap-4 rounded-2xl bg-frambuesa px-5 py-4 text-sm font-semibold text-white shadow-xl sm:bottom-8";
    aviso.textContent = mensaje;
    document.body.append(aviso);
    ocultarAviso(aviso);
  };

  const actualizarContador = (cantidad) => {
    document.querySelectorAll("[data-carrito-cantidad]").forEach((c) => {
      c.textContent = cantidad;
      c.classList.toggle("hidden", cantidad === 0);
    });
    document.querySelectorAll("[data-carrito-enlace]").forEach((a) =>
      a.setAttribute("aria-label", `Carrito, ${cantidad} productos`)
    );
  };

  document.addEventListener("submit", async (e) => {
    const form = e.target;
    if (!(form instanceof HTMLFormElement) || !form.action.endsWith("/carrito/agregar")) return;
    e.preventDefault();
    const boton = form.querySelector("button[type=submit]");
    if (boton) boton.disabled = true;
    try {
      const resp = await fetch(form.action, {
        method: "POST",
        body: new FormData(form),
        headers: { Accept: "application/json" },
      });
      if (resp.status === 409) {
        const datos = await resp.json();
        mostrarError(datos.error);
        return;
      }
      if (!resp.ok) throw new Error(resp.status);
      const datos = await resp.json();
      actualizarContador(datos.cantidadCarrito);
      mostrarAviso(datos.producto);
    } catch {
      form.submit(); // si falla, se usa el envío normal
    } finally {
      if (boton) boton.disabled = false;
    }
  });

  // El aviso de "agregado al carrito" se va solo
  function ocultarAviso(aviso) {
    setTimeout(() => {
      aviso.style.transition = "opacity 200ms ease, transform 200ms ease";
      aviso.style.opacity = "0";
      aviso.style.transform = "translateY(8px)";
      setTimeout(() => aviso.remove(), 220);
    }, 3500);
  }
  const avisoInicial = document.querySelector("[data-aviso]");
  if (avisoInicial) ocultarAviso(avisoInicial);
});
