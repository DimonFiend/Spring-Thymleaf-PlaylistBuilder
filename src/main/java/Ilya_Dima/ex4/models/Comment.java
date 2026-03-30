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
 * Represents a user’s comment on a playlist.
 * <p>
 * Each comment has an author (User), is tied to a specific UserPlaylist,
 * and contains the comment text (message).
 * </p>
 */
@Entity
@Getter
@Setter
public class Comment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String message;

    @ManyToOne
    @JoinColumn(name = "user_id") // Author of the comment
    private User user;

    @ManyToOne
    @JoinColumn(name = "playlist_id") // playlist this comment is on
    private UserPlaylist playlist;

}
