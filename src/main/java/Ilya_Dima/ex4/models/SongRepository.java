package Ilya_Dima.ex4.models;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
/**
 * Repository interface for {@link Song} entities.
 * Provides CRUD operations and custom query methods
 * for searching and filtering songs.
 */
public interface SongRepository extends CrudRepository<Song, Long> {
    List<Song> findAll();

    Song findByFilename(String filename);

    List<Song> findByCategoryName(String name);

    Song findBySongNameAndSongAuthor(String songName, String songAuthor);

    List<Song> findByCategoryNameAndSongAuthor(String category, String author);

    List<Song> findBySongAuthor(String author);

    @Query("SELECT DISTINCT s.songAuthor FROM Song s ORDER BY s.songAuthor ASC")
    List<String> findDistinctSongAuthorsOrdered();
}
