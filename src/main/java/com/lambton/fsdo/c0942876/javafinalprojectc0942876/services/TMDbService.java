package com.lambton.fsdo.c0942876.javafinalprojectc0942876.services;




import com.lambton.fsdo.c0942876.javafinalprojectc0942876.entities.MovieDTO;
import com.lambton.fsdo.c0942876.javafinalprojectc0942876.entities.MovieSearchResponseDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Collections;
import java.util.List;

@Service
public class TMDbService {

    private static final Logger logger = LoggerFactory.getLogger(TMDbService.class);

    private final WebClient webClient;
    private final String apiKey;
    private final String imageBaseUrl;

    public TMDbService(@Value("${tmdb.api.base-url}") String baseUrl,
                       @Value("${tmdb.api.key}") String apiKey,
                       @Value("${tmdb.image.base-url}") String imageBaseUrl) {
        this.apiKey = apiKey;
        this.imageBaseUrl = imageBaseUrl;
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }

    /**
     * Get trending movies for the day
     * @return List of trending movies
     */
    public List<MovieDTO> getTrendingMovies() {
        try {
            logger.info("Fetching trending movies from TMDb API");

            MovieSearchResponseDTO response = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/trending/movie/day")
                            .queryParam("api_key", apiKey)
                            .build())
                    .retrieve()
                    .bodyToMono(MovieSearchResponseDTO.class)
                    .timeout(Duration.ofSeconds(10))
                    .block();

            if (response != null && response.getResults() != null) {
                logger.info("Successfully fetched {} trending movies", response.getResults().size());
                return response.getResults();
            }

            logger.warn("No trending movies found in response");
            return Collections.emptyList();

        } catch (WebClientResponseException e) {
            logger.error("Error fetching trending movies: HTTP {}", e.getStatusCode(), e);
            return Collections.emptyList();
        } catch (Exception e) {
            logger.error("Unexpected error fetching trending movies", e);
            return Collections.emptyList();
        }
    }

    /**
     * Get popular movies
     * @param page Page number for pagination
     * @return List of popular movies
     */
    public List<MovieDTO> getPopularMovies(int page) {
        try {
            logger.info("Fetching popular movies (page {}) from TMDb API", page);

            MovieSearchResponseDTO response = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/movie/popular")
                            .queryParam("api_key", apiKey)
                            .queryParam("page", page)
                            .build())
                    .retrieve()
                    .bodyToMono(MovieSearchResponseDTO.class)
                    .timeout(Duration.ofSeconds(10))
                    .block();

            if (response != null && response.getResults() != null) {
                logger.info("Successfully fetched {} popular movies", response.getResults().size());
                return response.getResults();
            }

            return Collections.emptyList();

        } catch (WebClientResponseException e) {
            logger.error("Error fetching popular movies: HTTP {}", e.getStatusCode(), e);
            return Collections.emptyList();
        } catch (Exception e) {
            logger.error("Unexpected error fetching popular movies", e);
            return Collections.emptyList();
        }
    }

    /**
     * Search movies by query
     * @param query Search query
     * @param page Page number for pagination
     * @return List of movies matching the search query
     */
    public List<MovieDTO> searchMovies(String query, int page) {
        try {
            logger.info("Searching movies with query: '{}' (page {})", query, page);

            MovieSearchResponseDTO response = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/search/movie")
                            .queryParam("api_key", apiKey)
                            .queryParam("query", query)
                            .queryParam("page", page)
                            .build())
                    .retrieve()
                    .bodyToMono(MovieSearchResponseDTO.class)
                    .timeout(Duration.ofSeconds(10))
                    .block();

            if (response != null && response.getResults() != null) {
                logger.info("Found {} movies for query '{}'", response.getResults().size(), query);
                return response.getResults();
            }

            return Collections.emptyList();

        } catch (WebClientResponseException e) {
            logger.error("Error searching movies: HTTP {}", e.getStatusCode(), e);
            return Collections.emptyList();
        } catch (Exception e) {
            logger.error("Unexpected error searching movies", e);
            return Collections.emptyList();
        }
    }

    /**
     * Get movie details by ID
     * @param movieId TMDb movie ID
     * @return Movie details
     */
    public MovieDTO getMovieDetails(Long movieId) {
        try {
            logger.info("Fetching movie details for ID: {}", movieId);

            MovieDTO movie = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/movie/{id}")
                            .queryParam("api_key", apiKey)
                            .build(movieId))
                    .retrieve()
                    .bodyToMono(MovieDTO.class)
                    .timeout(Duration.ofSeconds(10))
                    .block();

            if (movie != null) {
                logger.info("Successfully fetched details for movie: {}", movie.getTitle());
            }

            return movie;

        } catch (WebClientResponseException e) {
            logger.error("Error fetching movie details for ID {}: HTTP {}", movieId, e.getStatusCode(), e);
            return null;
        } catch (Exception e) {
            logger.error("Unexpected error fetching movie details for ID {}", movieId, e);
            return null;
        }
    }

    /**
     * Get now playing movies
     * @return List of currently playing movies
     */
    public List<MovieDTO> getNowPlayingMovies() {
        try {
            logger.info("Fetching now playing movies from TMDb API");

            MovieSearchResponseDTO response = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/movie/now_playing")
                            .queryParam("api_key", apiKey)
                            .build())
                    .retrieve()
                    .bodyToMono(MovieSearchResponseDTO.class)
                    .timeout(Duration.ofSeconds(10))
                    .block();

            if (response != null && response.getResults() != null) {
                logger.info("Successfully fetched {} now playing movies", response.getResults().size());
                return response.getResults();
            }

            return Collections.emptyList();

        } catch (WebClientResponseException e) {
            logger.error("Error fetching now playing movies: HTTP {}", e.getStatusCode(), e);
            return Collections.emptyList();
        } catch (Exception e) {
            logger.error("Unexpected error fetching now playing movies", e);
            return Collections.emptyList();
        }
    }

    /**
     * Get complete image URL from poster path
     * @param posterPath Poster path from TMDb
     * @return Complete image URL
     */
    public String getImageUrl(String posterPath) {
        if (posterPath == null || posterPath.isEmpty()) {
            return "/images/no-poster.jpg"; // Default image
        }
        return imageBaseUrl + posterPath;
    }

    /**
     * Get backdrop image URL
     * @param backdropPath Backdrop path from TMDb
     * @return Complete backdrop image URL
     */
    public String getBackdropUrl(String backdropPath) {
        if (backdropPath == null || backdropPath.isEmpty()) {
            return "/images/no-backdrop.jpg"; // Default backdrop
        }
        return "https://image.tmdb.org/t/p/w1280" + backdropPath;
    }
}