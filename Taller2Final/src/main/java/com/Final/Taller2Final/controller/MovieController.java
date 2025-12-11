package com.Final.Taller2Final.controller;

import com.Final.Taller2Final.dto.Review;
import com.Final.Taller2Final.model.Pelicula;
import com.Final.Taller2Final.model.Resena;
import com.Final.Taller2Final.service.FavoritoService;
import com.Final.Taller2Final.service.PeliculaService;
import com.Final.Taller2Final.service.ResenaService;
import com.Final.Taller2Final.service.TmdbService;
import com.Final.Taller2Final.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;
import java.util.Optional;

@Controller
public class MovieController {
    @Autowired
    private TmdbService tmdbService;
    @Autowired
    private PeliculaService peliculaService;
    @Autowired
    private UsuarioService usuarioService;
    @Autowired
    private FavoritoService favoritoService;
    @Autowired
    private ResenaService resenaService;
    
    @GetMapping("/search")
    public String searchMovies(@RequestParam String query, Model model, Authentication authentication) {
        try {
            List<Pelicula> peliculas = peliculaService.buscarPelicula(query);
            
            model.addAttribute("peliculas", peliculas);
            model.addAttribute("query", query);
            
            //Mostrar usuario en home
            if (authentication != null) {
                String email = authentication.getName();
                usuarioService.buscarPorEmail(email).ifPresent(usuario -> {
                    model.addAttribute("nombreUsuario", usuario.getNombre());
                });
            }
            
            return "home";
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", "Error al buscar películas: " + e.getMessage());
            return "home";
        }
    }

    @GetMapping("/movie")
    public String verDetallePelicula(@RequestParam Long id, Model model, Authentication authentication) {
        try {
            Optional<Pelicula> pelicula = peliculaService.obtenerPorId(id);
            
            if (pelicula.isPresent()) {
                Pelicula peli = pelicula.get();
                model.addAttribute("pelicula", peli);
                
                System.out.println("Película: " + peli.getTitulo() + " (ID Local: " + peli.getIdPelicula() + ", TMDB ID: " + peli.getTmdbId() + ")");
                
                // Obtener reseñas locales
                List<Resena> resenasLocales = resenaService.obtenerResenasPelicula(id);
                model.addAttribute("resenas", resenasLocales);
                System.out.println("Reseñas locales: " + resenasLocales.size());
                
                // Obtener reseñas de TMDB usando tmdbId
                List<Review> resenasTmdb = List.of();
                if (peli.getTmdbId() != null) {
                    System.out.println("🔍 Buscando reseñas de TMDB para ID: " + peli.getTmdbId());
                    resenasTmdb = tmdbService.getMovieReviews(peli.getTmdbId());
                    System.out.println("Reseñas de TMDB encontradas: " + resenasTmdb.size());
                } else {
                    System.out.println("Esta película no tiene id");
                }
                
                model.addAttribute("resenasTmdb", resenasTmdb);
                model.addAttribute("totalResenasTmdb", resenasTmdb.size());
                
                // Calcular promedio de calificación (solo locales)
                Double promedio = resenaService.calcularPromedioCalificacion(id);
                model.addAttribute("promedioCalificacion", String.format("%.1f", promedio));
                
                // Contar total de reseñas locales
                long totalResenas = resenaService.contarResenas(id);
                model.addAttribute("totalResenas", totalResenas);
                
                // Agregar nombre del usuario
                if (authentication != null) {
                    String email = authentication.getName();
                    usuarioService.buscarPorEmail(email).ifPresent(usuario -> {
                        model.addAttribute("nombreUsuario", usuario.getNombre());
                        model.addAttribute("usuarioActual", usuario.getNombre());
                        
                        boolean esFavorito = favoritoService.esFavorito(usuario, id);
                        model.addAttribute("esFavorito", esFavorito);
                    });
                }
                
                return "movie-detail";
            } else {
                model.addAttribute("error", "Película no encontrada");
                return "redirect:/";
            }
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", "Error al cargar la película: " + e.getMessage());
            return "redirect:/";
        }
    }
    }