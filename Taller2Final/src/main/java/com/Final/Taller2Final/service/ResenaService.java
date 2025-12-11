package com.Final.Taller2Final.service;

import com.Final.Taller2Final.model.Resena;
import com.Final.Taller2Final.model.Pelicula;
import com.Final.Taller2Final.model.Usuario;
import com.Final.Taller2Final.repository.ResenaRepository;
import com.Final.Taller2Final.repository.PeliculaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ResenaService {
    
    @Autowired
    private ResenaRepository resenaRepository;
    
    @Autowired
    private PeliculaRepository peliculaRepository;
    
    // Crear reseña
    @Transactional
    public Resena crearResena(Usuario usuario, Long peliculaId, Integer calificacion, String comentario) {
        Optional<Pelicula> peliculaOpt = peliculaRepository.findById(peliculaId);
        
        if (peliculaOpt.isEmpty()) {
            throw new RuntimeException("Película no encontrada");
        }
        
        Pelicula pelicula = peliculaOpt.get();
        
        
        // Validar calificación
        if (calificacion < 1 || calificacion > 5) {
            throw new RuntimeException("La calificación debe estar entre 1 y 5");
        }
        
        Resena resena = new Resena();
        resena.setUsuario(usuario);
        resena.setPelicula(pelicula);
        resena.setCalificacion(calificacion);
        resena.setComentario(comentario);
        
        return resenaRepository.save(resena);
    }
    
    
    // Eliminar reseña por ID
    @Transactional
    public void eliminarResena(Long resenaId) {
        Optional<Resena> resenaOpt = resenaRepository.findById(resenaId);
        
        if (resenaOpt.isEmpty()) {
            throw new RuntimeException("Reseña no encontrada");
        }
        
        resenaRepository.delete(resenaOpt.get());
    }
    
    // Obtener todas las reseñas de una película
    public List<Resena> obtenerResenasPelicula(Long peliculaId) {
        Optional<Pelicula> peliculaOpt = peliculaRepository.findById(peliculaId);
        
        if (peliculaOpt.isEmpty()) {
            throw new RuntimeException("Película no encontrada");
        }
        
        return resenaRepository.findByPeliculaOrderByFechaCreacionDesc(peliculaOpt.get());
    }
    
    // Obtener reseña específica de un usuario para una película
    public Optional<Resena> obtenerResenaUsuario(Usuario usuario, Long peliculaId) {
        Optional<Pelicula> peliculaOpt = peliculaRepository.findById(peliculaId);
        
        if (peliculaOpt.isEmpty()) {
            return Optional.empty();
        }
        
        return resenaRepository.findByUsuarioAndPelicula(usuario, peliculaOpt.get());
    }
    
    
    // Obtener todas las reseñas de un usuario
    public List<Resena> obtenerResenasUsuario(Usuario usuario) {
        return resenaRepository.findByUsuarioOrderByFechaCreacionDesc(usuario);
    }
    
    // Calcular calificación promedio de una película
    public Double calcularPromedioCalificacion(Long peliculaId) {
        Optional<Pelicula> peliculaOpt = peliculaRepository.findById(peliculaId);
        
        if (peliculaOpt.isEmpty()) {
            return 0.0;
        }
        
        Double promedio = resenaRepository.calcularPromedioCalificacion(peliculaOpt.get());
        return promedio != null ? Math.round(promedio * 10.0) / 10.0 : 0.0;
    }
    
    // Contar reseñas de una película
    public long contarResenas(Long peliculaId) {
        Optional<Pelicula> peliculaOpt = peliculaRepository.findById(peliculaId);
        
        if (peliculaOpt.isEmpty()) {
            return 0;
        }
        
        return resenaRepository.countByPelicula(peliculaOpt.get());
    }
    
    // Verificar si una reseña pertenece a un usuario
    public boolean esResenaDelUsuario(Long resenaId, Usuario usuario) {
        Optional<Resena> resenaOpt = resenaRepository.findById(resenaId);
        
        if (resenaOpt.isEmpty()) {
            return false;
        }
        
        return resenaOpt.get().getUsuario().getIdUsuario().equals(usuario.getIdUsuario());
    }
}