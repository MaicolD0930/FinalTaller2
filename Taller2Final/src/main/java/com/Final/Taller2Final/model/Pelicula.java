package com.Final.Taller2Final.model;

import jakarta.persistence.*;
import lombok.Data;
import java.util.List;

@Entity
@Table(name = "peliculas")
@Data
public class Pelicula {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPelicula;
    
    @Column(nullable = false)
    private String titulo;
    
    private Integer anio;
    
    private String genero;
    
    private String director;
    
    @Column(length = 2000)
    private String sinopsis;
    
    @Column(name = "poster_url")
    private String posterUrl;
    
    @Column(nullable = false)
    private String origen; // "API Externa" o "Local"
    
    @Column(name = "tmdb_id", unique = true)
    private Long tmdbId; // ID de TMDb para evitar duplicados
    
    @OneToMany(mappedBy = "pelicula", cascade = CascadeType.ALL)
    private List<Resena> resenas;
    
    @OneToMany(mappedBy = "pelicula", cascade = CascadeType.ALL)
    private List<Favorito> favoritos;
}