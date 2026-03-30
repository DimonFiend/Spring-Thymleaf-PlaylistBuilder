package Ilya_Dima.ex4.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import Ilya_Dima.ex4.models.Song;
import Ilya_Dima.ex4.models.SongRepository;
import Ilya_Dima.ex4.models.User;
import Ilya_Dima.ex4.models.UserDto;
import Ilya_Dima.ex4.models.UserPurchase;
import Ilya_Dima.ex4.models.UserPurchaseRepository;
import Ilya_Dima.ex4.models.UserRepository;
import Ilya_Dima.ex4.models.UserRole;
import Ilya_Dima.ex4.models.UserRoleRepository;
import Ilya_Dima.ex4.utils.ShoppingCart;
import jakarta.transaction.Transactional;
/**
 * Service for user-related operations: registration, role management,
 * and purchasing songs.
 */
@Service
public class UserService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SongRepository songRepository;

    @Autowired
    private UserPurchaseRepository userPurchaseRepository;

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Autowired
    private ShoppingCart cart;

    /**
     * Registers a new user with encoded password and default ROLE_USER.
     *
     * @param userDto DTO containing registration data
     */
    public void registerNewUser(UserDto userDto) {
        var bCryptPasswordEncoder = new BCryptPasswordEncoder();
        User user = new User();
        user.setMail(userDto.getMail());
        user.setName(userDto.getName());
        user.setPassword(bCryptPasswordEncoder.encode(userDto.getPassword()));
        user.setRole("ROLE_USER");

        userRepository.save(user);
    }

    /**
     * Checks if an email is already registered.
     *
     * @param email the email to check
     * @return true if exists, false otherwise
     */
    public boolean emailExists(String email) {
        return userRepository.findByMail(email) != null;
    }

    /**
     * Retrieves all users.
     *
     * @return list of all User entities
     */
    public List<User> findAll() {
        return userRepository.findAll();
    }

    /**
     * Fetches a user by email.
     *
     * @param mail the user's email
     * @return the User entity or null if not found
     */
    public User getByMail(String mail) {
        return userRepository.findByMail(mail);
    }

    /**
     * Purchases a single song for the given user, if not already purchased.
     *
     * @param user the User making the purchase
     * @param id   the song ID to purchase
     */
    @Transactional
    public void purchaseSong(User user, Long id) {
        Optional<Song> optSong = songRepository.findById(id);
        if (optSong.isEmpty())
            return; // error?

        Song song = optSong.get();

        boolean alreadyPurchased = userPurchaseRepository
                .findByUserIdAndSongId(user.getId(), song.getId())
                .isPresent();

        if (!alreadyPurchased) {
            UserPurchase purchase = new UserPurchase();
            purchase.setUser(user);
            purchase.setSong(song);
            purchase.setPurchasedAt(LocalDateTime.now());

            userPurchaseRepository.save(purchase);
            user.getPurchases().add(purchase);
        }
    }

    /**
     * Purchases all songs currently in the shopping cart for the user.
     *
     * @param user the User making the purchases
     */
    @Transactional
    public void purchaseSongsInCart(User user) {
        List<Song> items = cart.getItems();
        for (Song song : items) {
            purchaseSong(user, song.getId());
        }
    }

    /**
     * Returns all available roles from the database.
     *
     * @return list of role names
     */
    public List<String> findAllRoles() {
        List<String> result = new ArrayList<>();

        for (UserRole userRole : userRoleRepository.findAll()) {
            result.add(userRole.getRole());
        }

        return result;
    }

    /**
     * Updates a user's role if the user and role exist.
     *
     * @param userId  the user's ID
     * @param newRole the new role name
     */
    public void updateRole(Long userId, String newRole) {
        Optional<User> u = userRepository.findById(userId);
        if (u.isEmpty() || !userRoleRepository.existsByRole(newRole))
            return;

        User user = u.get();
        user.setRole(newRole);
        userRepository.save(user);
    }
}
