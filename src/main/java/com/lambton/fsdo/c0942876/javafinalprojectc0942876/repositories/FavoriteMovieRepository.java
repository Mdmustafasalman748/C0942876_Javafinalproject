package com.lambton.fsdo.c0942876.javafinalprojectc0942876.repositories;




import com.lambton.fsdo.c0942876.javafinalprojectc0942876.entities.FavoriteMovie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteMovieRepository extends JpaRepository<FavoriteMovie, Long> {

    /**
     * Find a favorite movie by TMDb ID
     * @param tmdbId The Movie Database ID
     * @return Optional containing the favorite movie if found
     */
    Optional<FavoriteMovie> findByTmdbId(Long tmdbId);

    /**
     * Check if a movie is already in favorites by TMDb ID
     * @param tmdbId The Movie Database ID
     * @return true if movie exists in favorites, false otherwise
     */
    boolean existsByTmdbId(Long tmdbId);

    /**
     * Delete a favorite movie by TMDb ID
     * @param tmdbId The Movie Database ID
     */
    void deleteByTmdbId(Long tmdbId);

    /**
     * Find all favorite movies ordered by added date (newest first)
     * @return List of favorite movies
     */
    List<FavoriteMovie> findAllByOrderByAddedDateDesc();

    /**
     * Find favorite movies by title containing search term (case insensitive)
     * @param title Search term for movie title
     * @return List of matching favorite movies
     */
    List<FavoriteMovie> findByTitleContainingIgnoreCase(String title);

    /**
     * Find top rated favorite movies
     * @param limit Maximum number of movies to return
     * @return List of top rated favorite movies
     */
    @Query("SELECT f FROM FavoriteMovie f ORDER BY f.voteAverage DESC LIMIT :limit")
    List<FavoriteMovie> findTopRatedFavorites(@Param("limit") int limit);

    /**
     * Count total number of favorite movies
     * @return Number of favorite movies
     */
    long count();

    /**
     * Find favorite movies by genre containing search term
     * @param genre Genre to search for
     * @return List of favorite movies containing the genre
     */
    List<FavoriteMovie> findByGenresContainingIgnoreCase(String genre);
}