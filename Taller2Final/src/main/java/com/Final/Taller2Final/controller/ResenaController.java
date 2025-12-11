package com.Final.Taller2Final.controller;

import com.Final.Taller2Final.model.Resena;
import com.Final.Taller2Final.model.Usuario;
import com.Final.Taller2Final.service.ResenaService;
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
import java.util.stream.Collectors;

@Controller
public class ResenaController {
    
    @Autowired
    private ResenaService resenaService;
    
    @Autowired
    private UsuarioService usuarioService;
    
    //Crear reseña
    @PostMapping("/api/resenas/crear")
    @ResponseBody
    public ResponseEntity<?> crearResena(@RequestParam Long peliculaId,
                                         @RequestParam Integer calificacion,
                                         @RequestParam String comentario,
                                         Authentication authentication) {
        try {
            String email = authentication.getName();
            Optional<Usuario> usuarioOpt = usuarioService.buscarPorEmail(email);
            
            if (usuarioOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Usuario no autenticado"));
            }
            
            Resena resena = resenaService.crearResena(usuarioOpt.get(), peliculaId, calificacion, comentario);
            
            Map<String, Object> response = new HashMap<>();
            response.put("mensaje", "Reseña publicada exitosamente");
            response.put("resena", Map.of(
                "id", resena.getIdResena(),
                "calificacion", resena.getCalificacion(),
                "comentario", resena.getComentario(),
                "usuario", resena.getUsuario().getNombre()
            ));
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }

    
    // API REST: Eliminar reseña por ID
    @DeleteMapping("/api/resenas/eliminar/{resenaId}")
    @ResponseBody
    public ResponseEntity<?> eliminarResenaPorId(@PathVariable Long resenaId,
                                                Authentication authentication) {
        try {
            String email = authentication.getName();
            Optional<Usuario> usuarioOpt = usuarioService.buscarPorEmail(email);
            
            if (usuarioOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Usuario no autenticado"));
            }
            
            // Verificar que la reseña sea del usuario
            if (!resenaService.esResenaDelUsuario(resenaId, usuarioOpt.get())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "No puedes eliminar una reseña que no es tuya"));
            }
            
            resenaService.eliminarResena(resenaId);
            
            return ResponseEntity.ok(Map.of("mensaje", "Reseña eliminada exitosamente"));
            
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    //Obtener reseñas de una película
    @GetMapping("/api/resenas/pelicula/{peliculaId}")
    @ResponseBody
    public ResponseEntity<?> obtenerResenasPelicula(@PathVariable Long peliculaId) {
        try {
            List<Resena> resenas = resenaService.obtenerResenasPelicula(peliculaId);

            List<Map<String, Object>> resenasDto = resenas.stream()
                .map(r -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", r.getIdResena());
                    map.put("usuario", r.getUsuario().getNombre());
                    map.put("calificacion", r.getCalificacion());
                    map.put("comentario", r.getComentario());
                    map.put("fecha", r.getFechaCreacion().toString());
                    return map;
                })
                .collect(Collectors.toList());
            
            Map<String, Object> response = new HashMap<>();
            response.put("resenas", resenasDto);
            response.put("total", resenas.size());
            response.put("promedio", resenaService.calcularPromedioCalificacion(peliculaId));
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }
    
    //Ver mis reseñas
    @GetMapping("/mis-resenas")
    public String verMisResenas(Model model, Authentication authentication) {
        try {
            String email = authentication.getName();
            Optional<Usuario> usuarioOpt = usuarioService.buscarPorEmail(email);
            
            if (usuarioOpt.isEmpty()) {
                return "redirect:/login";
            }
            
            Usuario usuario = usuarioOpt.get();
            List<Resena> resenas = resenaService.obtenerResenasUsuario(usuario);
            
            model.addAttribute("resenas", resenas);
            model.addAttribute("nombreUsuario", usuario.getNombre());
            
            return "mis-resenas";
            
        } catch (Exception e) {
            model.addAttribute("error", "Error al cargar reseñas: " + e.getMessage());
            return "mis-resenas";
        }
    }
}