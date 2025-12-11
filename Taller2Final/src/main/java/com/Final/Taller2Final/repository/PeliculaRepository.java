package com.Final.Taller2Final.repository;

import com.Final.Taller2Final.model.Pelicula;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PeliculaRepository extends JpaRepository<Pelicula, Long> {
    Optional<Pelicula> findByTmdbId(Long tmdbId);
    List<Pelicula> findByTituloContainingIgnoreCase(String titulo);
    boolean existsByTmdbId(Long tmdbId);
}