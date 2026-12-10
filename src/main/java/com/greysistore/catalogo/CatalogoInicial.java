package com.greysistore.catalogo;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** Al arrancar, guarda los productos iniciales si la base de datos está vacía. */
@Component
public class CatalogoInicial implements ApplicationRunner {

    private final CatalogoService catalogo;

    public CatalogoInicial(CatalogoService catalogo) {
        this.catalogo = catalogo;
    }

    @Override
    public void run(ApplicationArguments args) {
        catalogo.sembrarSiEstaVacio();
    }
}
