package com.greysistore.catalogo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductoRepository extends JpaRepository<ProductoEntidad, Long> {

    List<ProductoEntidad> findByActivoTrueOrderByIdAsc();

    Optional<ProductoEntidad> findBySlug(String slug);

    Optional<ProductoEntidad> findBySlugAndActivoTrue(String slug);

    boolean existsBySlug(String slug);
}
