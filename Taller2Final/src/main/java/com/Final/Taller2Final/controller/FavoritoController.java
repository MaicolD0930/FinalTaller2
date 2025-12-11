package com.Final.Taller2Final.controller;

import com.Final.Taller2Final.model.Favorito;
import com.Final.Taller2Final.model.Pelicula;
import com.Final.Taller2Final.model.Usuario;
import com.Final.Taller2Final.service.FavoritoService;
import com.Final.Taller2Final.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
public class FavoritoController {
    @Autowired
    private FavoritoService favoritoService;
    @Autowired
    private UsuarioService usuarioService;

    //Agregar favoritos
    @PostMapping("/api/favoritos/agregar")
    @ResponseBody
    public ResponseEntity<?> agregarFavorito(@RequestParam Long peliculaId, 
                                             Authentication authentication) {
        try {
            String email = authentication.getName();
            Optional<Usuario> usuarioOpt = usuarioService.buscarPorEmail(email);
            
            if (usuarioOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Usuario no autenticado"));
            }
            
            Favorito favorito = favoritoService.agregarFavorito(usuarioOpt.get(), peliculaId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("mensaje", "Película agregada a favoritos");
            response.put("favorito", Map.of(
                "id", favorito.getIdFavorito(),
                "peliculaId", favorito.getPelicula().getIdPelicula(),
                "titulo", favorito.getPelicula().getTitulo()
            ));
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }
    
//Eliminar favoritos
    @DeleteMapping("/api/favoritos/eliminar")
    @ResponseBody
    public ResponseEntity<?> eliminarFavorito(@RequestParam Long peliculaId, 
                                              Authentication authentication) {
        try {
            String email = authentication.getName();
            Optional<Usuario> usuarioOpt = usuarioService.buscarPorEmail(email);
            
            if (usuarioOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Usuario no autenticado"));
            }
            
            favoritoService.eliminarFavorito(usuarioOpt.get(), peliculaId);
            
            return ResponseEntity.ok(Map.of("mensaje", "Película eliminada de favoritos"));
            
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }
    
//Verificar favoritos
    @GetMapping("/api/favoritos/verificar")
    @ResponseBody
    public ResponseEntity<?> verificarFavorito(@RequestParam Long peliculaId, 
                                               Authentication authentication) {
        try {
            String email = authentication.getName();
            Optional<Usuario> usuarioOpt = usuarioService.buscarPorEmail(email);
            
            if (usuarioOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Usuario no autenticado"));
            }
            
            boolean esFavorito = favoritoService.esFavorito(usuarioOpt.get(), peliculaId);
            
            return ResponseEntity.ok(Map.of("esFavorito", esFavorito));
            
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    //Ver lista de favoritos
    @GetMapping("/favoritos")
    public String verFavoritos(Model model, Authentication authentication) {
        try {
            String email = authentication.getName();
            Optional<Usuario> usuarioOpt = usuarioService.buscarPorEmail(email);
            
            if (usuarioOpt.isEmpty()) {
                return "redirect:/login";
            }
            
            Usuario usuario = usuarioOpt.get();
            List<Pelicula> favoritos = favoritoService.obtenerFavoritosUsuario(usuario);
            
            model.addAttribute("favoritos", favoritos);
            model.addAttribute("nombreUsuario", usuario.getNombre());
            
            return "favoritos";
            
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar favoritos: " + e.getMessage());
            return "favoritos";
        }
    }
}