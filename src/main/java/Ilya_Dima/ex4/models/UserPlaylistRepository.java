package Ilya_Dima.ex4.models;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

/**
 * Repository for performing CRUD operations on {@link UserPlaylist} entities.
 * <p>
 * Extends Spring Data’s {@link CrudRepository} to inherit basic
 * create/read/update/delete methods, and adds two finder methods:
 * </p>
 * <ul>
 *   <li>{@link #findByShareTrue()} – retrieves all playlists marked as public.</li>
 *   <li>{@link #findByUser(User)} – retrieves all playlists owned by a given user.</li>
 * </ul>
 */
public interface UserPlaylistRepository extends CrudRepository<UserPlaylist, Long> {
    List<UserPlaylist> findByShareTrue();
    List<UserPlaylist> findByUser(User user);
}
