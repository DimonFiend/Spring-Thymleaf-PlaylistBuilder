package Ilya_Dima.ex4.models;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Transient;
import lombok.Getter;
import lombok.Setter;

/**
 * Represents a user-created playlist of songs.
 * <p>
 * Each playlist belongs to a single {@link User} and can contain
 * many {@link Song} entries via a join table.
 */
@Getter
@Setter
@Entity
public class UserPlaylist {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;

    private boolean share;
    private String name;

    @Transient
    private int likes;

    @ManyToOne
    private User user;

    @ManyToMany
    @JoinTable(name = "playlist_songs", joinColumns = @JoinColumn(name = "playlist_id"), inverseJoinColumns = @JoinColumn(name = "song_id"))
    private List<Song> songs = new ArrayList<>();

    private java.time.LocalDateTime createdAt = LocalDateTime.now();
}
