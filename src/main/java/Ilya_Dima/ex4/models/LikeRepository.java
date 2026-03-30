package Ilya_Dima.ex4.models;

import org.springframework.data.repository.CrudRepository;

import java.util.List;
/**
 * Spring Data repository for UserLike entities.
 * <p>
 * Provides CRUD operations plus custom methods to count, check, find,
 * and delete likes for playlists by user or playlist ID.
 * </p>
 */
public interface LikeRepository extends CrudRepository<UserLike, Long> {
    int countByPlaylistId(Long playlistId);
    boolean existsByUserAndPlaylist(User user, UserPlaylist playlist);
    boolean existsByUserAndPlaylistId(User user, Long playlistId);
    List<UserLike> findAllByUser(User user);
    void deleteByUserAndPlaylist(User user, UserPlaylist playlist);
    void deleteAllByPlaylistId(Long id);
}
