package com.Final.Taller2Final.controller;

import com.Final.Taller2Final.model.Usuario;
import com.Final.Taller2Final.service.UsuarioService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

@Controller
public class AuthController {
    
    @Autowired
    private UsuarioService usuarioService;
    
    @GetMapping("/")
    public String index() {
        return "redirect:/login";
    }
    
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }
    
    @GetMapping("/registro")
    public String registroPage(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "registro";
    }
    
    @PostMapping("/registro")
    public String registrarUsuario(@Valid @ModelAttribute Usuario usuario, 
                                    BindingResult result, 
                                    Model model) {
        if (result.hasErrors()) {
            model.addAttribute("error", result.getFieldError().getDefaultMessage());
            return "registro";
        }
        
        try {
            usuarioService.registrarUsuario(usuario);
            return "redirect:/login?registro=exitoso";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "registro";
        }
    }
    
    @GetMapping("/home")
    public String home(Model model, Authentication authentication) {
        if (authentication != null) {
            String email = authentication.getName();
            usuarioService.buscarPorEmail(email).ifPresent(usuario -> {
                model.addAttribute("nombreUsuario", usuario.getNombre());
            });
        }
        return "home";
    }
}