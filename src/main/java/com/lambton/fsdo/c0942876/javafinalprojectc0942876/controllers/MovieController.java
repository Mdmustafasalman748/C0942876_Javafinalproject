package com.lambton.fsdo.c0942876.javafinalprojectc0942876.controllers;


import com.lambton.fsdo.c0942876.javafinalprojectc0942876.entities.FavoriteMovie;
import com.lambton.fsdo.c0942876.javafinalprojectc0942876.entities.MovieDTO;
import com.lambton.fsdo.c0942876.javafinalprojectc0942876.services.FavoriteMovieService;
import com.lambton.fsdo.c0942876.javafinalprojectc0942876.services.TMDbService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class MovieController {

    private static final Logger logger = LoggerFactory.getLogger(MovieController.class);

    private final TMDbService tmdbService;
    private final FavoriteMovieService favoriteMovieService;

    public MovieController(TMDbService tmdbService, FavoriteMovieService favoriteMovieService) {
        this.tmdbService = tmdbService;
        this.favoriteMovieService = favoriteMovieService;
    }

    /**
     * Home page - Display trending movies
     */
    @GetMapping("/")
    public String home(Model model) {
        logger.info("Loading home page with trending movies");

        List<MovieDTO> trendingMovies = tmdbService.getTrendingMovies();

        model.addAttribute("movies", trendingMovies);
        model.addAttribute("pageTitle", "Trending Movies");
        model.addAttribute("currentPage", "trending");

        // Add favorite status for each movie
        for (MovieDTO movie : trendingMovies) {
            movie.setIsFavorite(favoriteMovieService.isInFavorites(movie.getId()));
        }

        return "movies/list";
    }

    /**
     * Popular movies page
     */
    @GetMapping("/popular")
    public String popular(@RequestParam(defaultValue = "1") int page, Model model) {
        logger.info("Loading popular movies page {}", page);

        List<MovieDTO> popularMovies = tmdbService.getPopularMovies(page);

        model.addAttribute("movies", popularMovies);
        model.addAttribute("pageTitle", "Popular Movies");
        model.addAttribute("currentPage", "popular");
        model.addAttribute("page", page);

        // Add favorite status for each movie
        for (MovieDTO movie : popularMovies) {
            movie.setIsFavorite(favoriteMovieService.isInFavorites(movie.getId()));
        }

        return "movies/list";
    }

    /**
     * Now playing movies page
     */
    @GetMapping("/now-playing")
    public String nowPlaying(Model model) {
        logger.info("Loading now playing movies");

        List<MovieDTO> nowPlayingMovies = tmdbService.getNowPlayingMovies();

        model.addAttribute("movies", nowPlayingMovies);
        model.addAttribute("pageTitle", "Now Playing");
        model.addAttribute("currentPage", "now-playing");

        // Add favorite status for each movie
        for (MovieDTO movie : nowPlayingMovies) {
            movie.setIsFavorite(favoriteMovieService.isInFavorites(movie.getId()));
        }

        return "movies/list";
    }

    /**
     * Search movies
     */
    @GetMapping("/search")
    public String search(@RequestParam(required = false) String query,
                         @RequestParam(defaultValue = "1") int page,
                         Model model) {

        if (query == null || query.trim().isEmpty()) {
            model.addAttribute("movies", List.of());
            model.addAttribute("pageTitle", "Search Movies");
            model.addAttribute("currentPage", "search");
            return "movies/list";
        }

        logger.info("Searching movies with query: '{}'", query);

        List<MovieDTO> searchResults = tmdbService.searchMovies(query.trim(), page);

        model.addAttribute("movies", searchResults);
        model.addAttribute("pageTitle", "Search Results for '" + query + "'");
        model.addAttribute("currentPage", "search");
        model.addAttribute("query", query);
        model.addAttribute("page", page);

        // Add favorite status for each movie
        for (MovieDTO movie : searchResults) {
            movie.setIsFavorite(favoriteMovieService.isInFavorites(movie.getId()));
        }

        return "movies/list";
    }

    /**
     * Movie detail page
     */
    @GetMapping("/movie/{id}")
    public String movieDetail(@PathVariable Long id, Model model) {
        logger.info("Loading movie detail page for ID: {}", id);

        MovieDTO movie = tmdbService.getMovieDetails(id);

        if (movie == null) {
            logger.warn("Movie not found for ID: {}", id);
            return "error/404";
        }

        boolean isFavorite = favoriteMovieService.isInFavorites(id);

        model.addAttribute("movie", movie);
        model.addAttribute("isFavorite", isFavorite);
        model.addAttribute("imageBaseUrl", tmdbService.getImageUrl(""));
        model.addAttribute("backdropUrl", tmdbService.getBackdropUrl(movie.getBackdropPath()));

        return "movies/detail";
    }

    /**
     * Favorites page
     */
    @GetMapping("/favorites")
    public String favorites(@RequestParam(required = false) String search, Model model) {
        logger.info("Loading favorites page");

        List<FavoriteMovie> favoriteMovies;

        if (search != null && !search.trim().isEmpty()) {
            favoriteMovies = favoriteMovieService.searchFavoritesByTitle(search.trim());
            model.addAttribute("search", search);
        } else {
            favoriteMovies = favoriteMovieService.getAllFavorites();
        }

        model.addAttribute("favoriteMovies", favoriteMovies);
        model.addAttribute("pageTitle", "My Favorites");
        model.addAttribute("currentPage", "favorites");
        model.addAttribute("favoritesCount", favoriteMovies.size());

        return "movies/favorites";
    }

    /**
     * Add movie to favorites (AJAX endpoint)
     */
    @PostMapping("/favorites/add/{movieId}")
    @ResponseBody
    public String addToFavorites(@PathVariable Long movieId, RedirectAttributes redirectAttributes) {
        logger.info("Adding movie {} to favorites", movieId);

        FavoriteMovie favoriteMovie = favoriteMovieService.addToFavorites(movieId);

        if (favoriteMovie != null) {
            return "success";
        } else {
            return "error";
        }
    }

    /**
     * Remove movie from favorites (AJAX endpoint)
     */
    @DeleteMapping("/favorites/remove/{movieId}")
    @ResponseBody
    public String removeFromFavorites(@PathVariable Long movieId) {
        logger.info("Removing movie {} from favorites", movieId);

        boolean removed = favoriteMovieService.removeFromFavorites(movieId);

        if (removed) {
            return "success";
        } else {
            return "error";
        }
    }

    /**
     * Toggle favorite status (AJAX endpoint)
     */
    @PostMapping("/favorites/toggle/{movieId}")
    @ResponseBody
    public String toggleFavorite(@PathVariable Long movieId) {
        logger.info("Toggling favorite status for movie {}", movieId);

        boolean isNowFavorite = favoriteMovieService.toggleFavorite(movieId);

        return isNowFavorite ? "added" : "removed";
    }

    /**
     * Check if movie is favorite (AJAX endpoint)
     */
    @GetMapping("/favorites/check/{movieId}")
    @ResponseBody
    public boolean checkFavorite(@PathVariable Long movieId) {
        return favoriteMovieService.isInFavorites(movieId);
    }

    /**
     * Get favorites count (AJAX endpoint)
     */
    @GetMapping("/favorites/count")
    @ResponseBody
    public long getFavoritesCount() {
        return favoriteMovieService.getFavoritesCount();
    }
}