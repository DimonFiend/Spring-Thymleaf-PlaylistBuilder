package Ilya_Dima.ex4.models;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
/**
 * Form backing object for creating or editing a playlist.
 * <p>
 * Captures the user’s input from the playlist-edit/create Thymeleaf form:
 * the new playlist’s name, its visibility flag, and the ordered list
 * of track IDs to include.
 * </p>
 */
@Data
@Getter @Setter
public class PlaylistForm {
    private String name;
    private Boolean share;
    private List<Long> trackIds;
}
