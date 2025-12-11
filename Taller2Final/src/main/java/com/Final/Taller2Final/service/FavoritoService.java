package com.Final.Taller2Final.service;

import com.Final.Taller2Final.model.Favorito;
import com.Final.Taller2Final.model.Pelicula;
import com.Final.Taller2Final.model.Usuario;
import com.Final.Taller2Final.repository.FavoritoRepository;
import com.Final.Taller2Final.repository.PeliculaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class FavoritoService {
    
    @Autowired
    private FavoritoRepository favoritoRepository;
    
    @Autowired
    private PeliculaRepository peliculaRepository;
    
    // Agregar película a favoritos
    @Transactional
    public Favorito agregarFavorito(Usuario usuario, Long peliculaId) {
        Optional<Pelicula> peliculaOpt = peliculaRepository.findById(peliculaId);
        
        if (peliculaOpt.isEmpty()) {
            throw new RuntimeException("Película no encontrada");
        }
        
        Pelicula pelicula = peliculaOpt.get();
        
        // Verificar si ya existe
        if (favoritoRepository.existsByUsuarioAndPelicula(usuario, pelicula)) {
            throw new RuntimeException("Esta película ya está en tus favoritos");
        }
        
        Favorito favorito = new Favorito();
        favorito.setUsuario(usuario);
        favorito.setPelicula(pelicula);
        
        return favoritoRepository.save(favorito);
    }
    
    // Eliminar de favoritos
    @Transactional
    public void eliminarFavorito(Usuario usuario, Long peliculaId) {
        Optional<Pelicula> peliculaOpt = peliculaRepository.findById(peliculaId);
        
        if (peliculaOpt.isEmpty()) {
            throw new RuntimeException("Película no encontrada");
        }
        
        favoritoRepository.deleteByUsuarioAndPelicula(usuario, peliculaOpt.get());
    }
    
    // Verificar si una película está en favoritos
    public boolean esFavorito(Usuario usuario, Long peliculaId) {
        Optional<Pelicula> peliculaOpt = peliculaRepository.findById(peliculaId);
        
        if (peliculaOpt.isEmpty()) {
            return false;
        }
        
        return favoritoRepository.existsByUsuarioAndPelicula(usuario, peliculaOpt.get());
    }
    
    // Obtener todos los favoritos de un usuario
    public List<Pelicula> obtenerFavoritosUsuario(Usuario usuario) {
        return favoritoRepository.findByUsuarioOrderByFechaAgregadoDesc(usuario)
                .stream()
                .map(Favorito::getPelicula)
                .collect(Collectors.toList());
    }
    
    // Obtener favoritos con información completa
    public List<Favorito> obtenerFavoritosCompletos(Usuario usuario) {
        return favoritoRepository.findByUsuarioOrderByFechaAgregadoDesc(usuario);
    }
}