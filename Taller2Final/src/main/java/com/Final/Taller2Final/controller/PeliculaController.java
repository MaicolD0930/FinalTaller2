package com.Final.Taller2Final.controller;

import com.Final.Taller2Final.model.Pelicula;
import com.Final.Taller2Final.service.PeliculaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PeliculaController {
    
    @Autowired
    private PeliculaService peliculaService;
    
    @GetMapping("/agregar-pelicula")
    public String mostrarFormulario(@RequestParam(required = false) String titulo, Model model) {
        Pelicula pelicula = new Pelicula();
        
        //PreCargar nombre peli
        if (titulo != null && !titulo.isEmpty()) {
            pelicula.setTitulo(titulo);
        }
        
        model.addAttribute("pelicula", pelicula);
        return "agregar-pelicula";
    }
    
    @PostMapping("/agregar-pelicula")
    public String agregarPelicula(@ModelAttribute Pelicula pelicula, Model model) {
        try {
            peliculaService.guardarPelicula(pelicula);
            return "redirect:/search?query=" + pelicula.getTitulo();
        } catch (Exception e) {
            model.addAttribute("error", "Error al agregar película: " + e.getMessage());
            return "agregar-pelicula";
        }
    }
}