package com.Final.Taller2Final.service;

import com.Final.Taller2Final.dto.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.List;

@Service
public class TmdbService {
    
    @Value("${tmdb.api.key}")
    private String apiKey;
    
    @Value("${tmdb.api.url}")
    private String apiUrl;
    
    @Value("${tmdb.image.base.url}")
    private String imageBaseUrl;
    
    private final RestTemplate restTemplate = new RestTemplate();
    
    public List<Movie> searchMovies(String query) {
        String url = String.format("%s/search/movie?api_key=%s&query=%s&language=es-ES",
                apiUrl, apiKey, query);
        
        MovieSearchResponse response = restTemplate.getForObject(url, MovieSearchResponse.class);
        return response != null ? response.getResults() : List.of();
    }
    
public List<Review> getMovieReviews(Long movieId) {
    try {
        String url = String.format("%s/movie/%d/reviews?api_key=%s&language=es-ES",
                apiUrl, movieId, apiKey);
        
        ReviewResponse response = restTemplate.getForObject(url, ReviewResponse.class);
        return response != null ? response.getResults() : List.of();
    } catch (Exception e) {
        // Si no se encuentra la película en TMDB, retornar lista vacía
        System.out.println("No se encontraron reseñas de TMDB para película ID: " + movieId);
        return List.of();
    }
}
    
    public String getFullPosterUrl(String posterPath) {
        return posterPath != null ? imageBaseUrl + posterPath : null;
    }

    public Movie getMovieById(Long movieId) {
    String url = String.format("%s/movie/%d?api_key=%s&language=es-ES",
            apiUrl, movieId, apiKey);
    
    return restTemplate.getForObject(url, Movie.class);
    }
}