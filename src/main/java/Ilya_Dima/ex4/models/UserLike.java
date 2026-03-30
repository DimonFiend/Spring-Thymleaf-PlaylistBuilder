package Ilya_Dima.ex4.models;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

/**
 * Represents a “like” that a user has given to a playlist.
 * <p>
 * Each instance links one {@link User} to one {@link UserPlaylist},
 * indicating that the user has liked that playlist.
 */
@Entity
@Getter
@Setter
public class UserLike {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id") // who gave the like
    private User user;

    @ManyToOne
    @JoinColumn(name = "playlist_id") // playlist this like is on
    private UserPlaylist playlist;
}
