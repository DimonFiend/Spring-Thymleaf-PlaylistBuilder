package Ilya_Dima.ex4.models;

import org.springframework.data.repository.CrudRepository;

import java.util.List;

/**
 * Spring Data repository for Comment entities.
 * <p>
 * Provides CRUD operations plus custom finder methods for comments
 * associated with a given playlist.
 * </p>
 */
public interface CommentRepository extends CrudRepository<Comment, Long> {
    List<Comment> findAllByPlaylistId(Long id);
    int countByPlaylistId(Long id);
    void deleteAllByPlaylistId(Long id);
}
