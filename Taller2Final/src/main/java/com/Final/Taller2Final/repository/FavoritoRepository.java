package com.Final.Taller2Final.repository;

import com.Final.Taller2Final.model.Favorito;
import com.Final.Taller2Final.model.Pelicula;
import com.Final.Taller2Final.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavoritoRepository extends JpaRepository<Favorito, Long> {
    
    // Buscar favorito específico de un usuario y película
    Optional<Favorito> findByUsuarioAndPelicula(Usuario usuario, Pelicula pelicula);
    
    // Verificar si existe
    boolean existsByUsuarioAndPelicula(Usuario usuario, Pelicula pelicula);
    
    // Obtener todos los favoritos de un usuario
    List<Favorito> findByUsuario(Usuario usuario);
    
    // Obtener todos los favoritos de un usuario ordenados por fecha
    List<Favorito> findByUsuarioOrderByFechaAgregadoDesc(Usuario usuario);
    
    // Eliminar favorito específico
    void deleteByUsuarioAndPelicula(Usuario usuario, Pelicula pelicula);
}