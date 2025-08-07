package com.lambton.fsdo.c0942876.javafinalprojectc0942876.services;


import com.lambton.fsdo.c0942876.javafinalprojectc0942876.entities.FavoriteMovie;
import com.lambton.fsdo.c0942876.javafinalprojectc0942876.entities.MovieDTO;
import com.lambton.fsdo.c0942876.javafinalprojectc0942876.repositories.FavoriteMovieRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
@Service
@Transactional
public class FavoriteMovieService {

    private static final Logger logger = LoggerFactory.getLogger(FavoriteMovieService.class);

    private final FavoriteMovieRepository favoriteMovieRepository;
    private final TMDbService tmdbService;

    public FavoriteMovieService(FavoriteMovieRepository favoriteMovieRepository,
                                TMDbService tmdbService) {
        this.favoriteMovieRepository = favoriteMovieRepository;
        this.tmdbService = tmdbService;
    }

    /**
     * Add a movie to favorites
     * @param movieId TMDb movie ID
     * @return FavoriteMovie entity if successful, null otherwise
     */
    public FavoriteMovie addToFavorites(Long movieId) {
        try {
            // Check if movie is already in favorites
            if (favoriteMovieRepository.existsByTmdbId(movieId)) {
                logger.info("Movie with ID {} is already in favorites", movieId);
                return favoriteMovieRepository.findByTmdbId(movieId).orElse(null);
            }

            // Fetch movie details from TMDb API
            MovieDTO movieDetails = tmdbService.getMovieDetails(movieId);
            if (movieDetails == null) {
                logger.error("Could not fetch movie details for ID: {}", movieId);
                return null;
            }

            // Create FavoriteMovie entity
            FavoriteMovie favoriteMovie = new FavoriteMovie(
                    movieDetails.getId(),
                    movieDetails.getTitle(),
                    movieDetails.getOverview(),
                    movieDetails.getPosterPath(),
                    movieDetails.getBackdropPath(),
                    movieDetails.getReleaseDateAsLocalDate(),
                    movieDetails.getVoteAverage(),
                    movieDetails.getVoteCount(),
                    movieDetails.getRuntime(),
                    movieDetails.getGenresAsString()
            );

            FavoriteMovie savedMovie = favoriteMovieRepository.save(favoriteMovie);
            logger.info("Successfully added movie '{}' to favorites", savedMovie.getTitle());

            return savedMovie;

        } catch (Exception e) {
            logger.error("Error adding movie {} to favorites", movieId, e);
            return null;
        }
    }

    /**
     * Remove a movie from favorites
     * @param movieId TMDb movie ID
     * @return true if successfully removed, false otherwise
     */
    public boolean removeFromFavorites(Long movieId) {
        try {
            if (!favoriteMovieRepository.existsByTmdbId(movieId)) {
                logger.info("Movie with ID {} is not in favorites", movieId);
                return false;
            }

            favoriteMovieRepository.deleteByTmdbId(movieId);
            logger.info("Successfully removed movie with ID {} from favorites", movieId);
            return true;

        } catch (Exception e) {
            logger.error("Error removing movie {} from favorites", movieId, e);
            return false;
        }
    }

    /**
     * Check if a movie is in favorites
     * @param movieId TMDb movie ID
     * @return true if movie is in favorites, false otherwise
     */
    public boolean isInFavorites(Long movieId) {
        return favoriteMovieRepository.existsByTmdbId(movieId);
    }

    /**
     * Get all favorite movies
     * @return List of all favorite movies ordered by added date (newest first)
     */
    public List<FavoriteMovie> getAllFavorites() {
        return favoriteMovieRepository.findAllByOrderByAddedDateDesc();
    }

    /**
     * Get favorite movie by TMDb ID
     * @param movieId TMDb movie ID
     * @return Optional containing the favorite movie if found
     */
    public Optional<FavoriteMovie> getFavoriteByTmdbId(Long movieId) {
        return favoriteMovieRepository.findByTmdbId(movieId);
    }

    /**
     * Search favorite movies by title
     * @param title Search term for movie title
     * @return List of matching favorite movies
     */
    public List<FavoriteMovie> searchFavoritesByTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            return getAllFavorites();
        }
        return favoriteMovieRepository.findByTitleContainingIgnoreCase(title.trim());
    }

    /**
     * Get top rated favorite movies
     * @param limit Maximum number of movies to return
     * @return List of top rated favorite movies
     */
    public List<FavoriteMovie> getTopRatedFavorites(int limit) {
        return favoriteMovieRepository.findTopRatedFavorites(limit);
    }

    /**
     * Get favorite movies by genre
     * @param genre Genre to search for
     * @return List of favorite movies containing the genre
     */
    public List<FavoriteMovie> getFavoritesByGenre(String genre) {
        if (genre == null || genre.trim().isEmpty()) {
            return getAllFavorites();
        }
        return favoriteMovieRepository.findByGenresContainingIgnoreCase(genre.trim());
    }

    /**
     * Get total count of favorite movies
     * @return Number of favorite movies
     */
    public long getFavoritesCount() {
        return favoriteMovieRepository.count();
    }

    /**
     * Toggle favorite status of a movie
     * @param movieId TMDb movie ID
     * @return true if movie was added to favorites, false if removed
     */
    public boolean toggleFavorite(Long movieId) {
        if (isInFavorites(movieId)) {
            removeFromFavorites(movieId);
            return false;
        } else {
            addToFavorites(movieId);
            return true;
        }
    }
}