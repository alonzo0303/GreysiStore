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
      const valor = Math.min(20, Math.max(1, (parseInt(campo.value, 10) || 1) + paso));
      campo.value = valor;
    };
    caja.querySelector("[data-menos]").addEventListener("click", () => cambiar(-1));
    caja.querySelector("[data-mas]").addEventListener("click", () => cambiar(1));
  });

  // En el carrito, cambiar la cantidad guarda al instante
  document.querySelectorAll("[data-auto-envio] select").forEach((select) =>
    select.addEventListener("change", () => select.form.submit())
  );

  // Reservas: al cambiar servicio o fecha, se recargan las horas libres
  const formReserva = document.querySelector("[data-reserva]");
  if (formReserva) {
    formReserva.querySelectorAll("[data-recargar]").forEach((campo) =>
      campo.addEventListener("change", () => {
        const params = new URLSearchParams();
        const servicio = formReserva.querySelector("#servicio").value;
        const fecha = formReserva.querySelector("#fecha").value;
        if (servicio) params.set("servicio", servicio);
        if (fecha) params.set("fecha", fecha);
        window.location.href = "/reservas?" + params.toString() + "#agenda";
      })
    );
  }

  // El aviso de "agregado al carrito" se va solo
  const aviso = document.querySelector("[data-aviso]");
  if (aviso) {
    setTimeout(() => {
      aviso.style.transition = "opacity 200ms ease, transform 200ms ease";
      aviso.style.opacity = "0";
      aviso.style.transform = "translateY(8px)";
      setTimeout(() => aviso.remove(), 220);
    }, 3500);
  }
});
