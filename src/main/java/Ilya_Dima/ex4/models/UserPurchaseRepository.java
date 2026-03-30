package Ilya_Dima.ex4.models;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

/**
 * Repository interface for managing {@link UserPurchase} entities.
 * Provides CRUD operations and custom lookup methods for purchases.
 */
public interface UserPurchaseRepository extends CrudRepository<UserPurchase, Long> {
    List<UserPurchase> findByUserId(Long userId);

    Optional<UserPurchase> findByUserIdAndSongId(Long userId, Long songId);

    void deleteBySongId(long id);
}
