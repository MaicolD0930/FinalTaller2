package com.Final.Taller2Final.repository;

import com.Final.Taller2Final.model.Resena;
import com.Final.Taller2Final.model.Pelicula;
import com.Final.Taller2Final.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ResenaRepository extends JpaRepository<Resena, Long> {
    
    // Buscar reseña específica de un usuario para una película
    Optional<Resena> findByUsuarioAndPelicula(Usuario usuario, Pelicula pelicula);
    
    // Verificar si un usuario ya reseñó una película
    boolean existsByUsuarioAndPelicula(Usuario usuario, Pelicula pelicula);
    
    // Obtener todas las reseñas de una película
    List<Resena> findByPeliculaOrderByFechaCreacionDesc(Pelicula pelicula);
    
    // Obtener todas las reseñas de un usuario
    List<Resena> findByUsuarioOrderByFechaCreacionDesc(Usuario usuario);
    
    // Calcular calificación promedio de una película
    @Query("SELECT AVG(r.calificacion) FROM Resena r WHERE r.pelicula = :pelicula")
    Double calcularPromedioCalificacion(@Param("pelicula") Pelicula pelicula);
    
    // Contar reseñas de una película
    long countByPelicula(Pelicula pelicula);
}