package com.Final.Taller2Final.service;

import com.Final.Taller2Final.dto.Movie;
import com.Final.Taller2Final.model.Pelicula;
import com.Final.Taller2Final.repository.PeliculaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class PeliculaService {
    
    @Autowired
    private PeliculaRepository peliculaRepository;
    
    @Autowired
    private TmdbService tmdbService;
    
    // 🔍 Buscar película: primero en BD local, luego en API externa
    @Transactional
    public List<Pelicula> buscarPelicula(String titulo) {
        System.out.println("🔍 Buscando: " + titulo);
        
        // 1. Buscar en BD local
        List<Pelicula> peliculasLocales = peliculaRepository.findByTituloContainingIgnoreCase(titulo);
        
        if (!peliculasLocales.isEmpty()) {
            System.out.println("✅ Encontradas en BD local: " + peliculasLocales.size());
            return peliculasLocales;
        }
        
        System.out.println("⚠️ No encontradas en BD local, buscando en TMDb...");
        
        // 2. Si no está en BD, buscar en API externa
        List<Movie> peliculasExternas = tmdbService.searchMovies(titulo);
        
        if (peliculasExternas.isEmpty()) {
            System.out.println("❌ No se encontraron resultados en TMDb");
            return new ArrayList<>();
        }
        
        System.out.println("✅ Encontradas en TMDb: " + peliculasExternas.size());
        
        // 3. Separar películas nuevas de las existentes
        List<Pelicula> peliculasNuevas = new ArrayList<>();
        List<Long> idsExistentes = new ArrayList<>();
        
        for (Movie movieDto : peliculasExternas) {
            if (!peliculaRepository.existsByTmdbId(movieDto.getId())) {
                peliculasNuevas.add(convertirDtoAEntidad(movieDto));
            } else {
                idsExistentes.add(movieDto.getId());
            }
        }
        
        // 4. Guardar todas las películas nuevas en UN SOLO batch (evita el error de prepared statement)
        List<Pelicula> peliculasGuardadas = new ArrayList<>();
        
        if (!peliculasNuevas.isEmpty()) {
            List<Pelicula> guardadas = peliculaRepository.saveAll(peliculasNuevas);
            peliculasGuardadas.addAll(guardadas);
            System.out.println("💾 Guardadas " + guardadas.size() + " películas nuevas en BD");
        }
        
        // 5. Obtener las películas que ya existían en BD
        for (Long tmdbId : idsExistentes) {
            peliculaRepository.findByTmdbId(tmdbId).ifPresent(peliculasGuardadas::add);
        }
        
        System.out.println("✅ Total películas retornadas: " + peliculasGuardadas.size());
        return peliculasGuardadas;
    }
    
    public Optional<Pelicula> obtenerPorId(Long id) {
        return peliculaRepository.findById(id);
    }
    
    @Transactional
    public Pelicula guardarPelicula(Pelicula pelicula) {
        try {
            pelicula.setOrigen("Local");
            Pelicula guardada = peliculaRepository.save(pelicula);
            System.out.println("✅ Película guardada: " + guardada.getTitulo() + " (ID: " + guardada.getIdPelicula() + ")");
            return guardada;
        } catch (Exception e) {
            System.err.println("❌ Error al guardar película: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Error al guardar película: " + e.getMessage(), e);
        }
    }
    
    // Convertir DTO de TMDb a entidad Pelicula
    private Pelicula convertirDtoAEntidad(Movie movieDto) {
        Pelicula pelicula = new Pelicula();
        pelicula.setTmdbId(movieDto.getId());
        pelicula.setTitulo(movieDto.getTitle());
        pelicula.setSinopsis(movieDto.getOverview());
        pelicula.setPosterUrl(tmdbService.getFullPosterUrl(movieDto.getPosterPath()));
        pelicula.setOrigen("API Externa");
        
        // Extraer año de releaseDate con manejo de errores
        if (movieDto.getReleaseDate() != null && !movieDto.getReleaseDate().isEmpty()) {
            try {
                pelicula.setAnio(Integer.parseInt(movieDto.getReleaseDate().substring(0, 4)));
            } catch (Exception e) {
                System.err.println("⚠️ Error al parsear fecha: " + movieDto.getReleaseDate());
            }
        }
        
        return pelicula;
    }
}