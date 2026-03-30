package Ilya_Dima.ex4.models;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * Data Transfer Object for a user playlist.
 * <p>
 * Carries playlist metadata (id, name, visibility, owner) along with
 * counts (likes, comments), track details (URLs, IDs, titles, artists),
 * and JSON-serialized track list for use in the UI.
 * </p>
 */

@Data
@Getter @Setter
public class PlaylistDto {
    private Long id;
    private boolean share;
    private String name;
    private int likes;
    private boolean liked;
    private int commentsCount;

    /**
     * Direct URLs to each track’s audio resource (e.g. “/Shop/audio/track.mp3”).
     * <p>
     * Used by the front-end player to stream the tracks.
     * </p>
     */
    private List<String> trackUrls;

    private String owner;

    /**
     * JSON-encoded array of {@link #trackUrls}.
     * <p>
     * Serialized via Jackson for inclusion in Thymeleaf data attributes.
     * </p>
     */
    private String tracksJson;

    List<Long> trackIds;
    private List<String> trackArtists;
    private List<String> trackTitles;
    private java.time.LocalDateTime createdAt;
}
