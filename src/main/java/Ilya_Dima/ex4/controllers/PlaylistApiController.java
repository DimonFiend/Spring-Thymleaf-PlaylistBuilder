package Ilya_Dima.ex4.controllers;

import Ilya_Dima.ex4.exceptions.SongNotFoundException;
import Ilya_Dima.ex4.models.UserPlaylist;
import Ilya_Dima.ex4.service.UserPlaylistService;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * REST API controller for managing playlists and their songs.
 * All routes are prefixed with `/api/playlists`.
 */
@RestController
@RequestMapping("/api/playlists")
@RequiredArgsConstructor
public class PlaylistApiController {

    private final UserPlaylistService userPlaylistService;

    /**
     * DTO for creating a new playlist.
     */
    @Data
    public static class CreatePlaylistDto {
        @NotBlank(message = "Playlist name must not be blank")
        private String name;

        @JsonProperty("isPublic")
        private boolean isPublic;
    }

    /**
     * DTO for adding a song to a playlist.
     */
    @Data
    public static class AddSongDto {
        @NotNull(message = "songId is required")
        private Long songId;
    }

    /**
     * GET  /api/playlists?songId={songId}
     * Returns all the current user's playlists, each annotated with
     * whether that playlist already contains the given song.
     *
     * @param songId    the ID of the song to check for membership
     * @param principal the authenticated user
     * @return 200 OK with a JSON array; or 401 if not authenticated
     */
    @GetMapping
    public ResponseEntity<?> listPlaylists(@RequestParam("songId") Long songId, Principal principal) {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        var pls = userPlaylistService
                .getPlaylistsForUser(principal.getName()) // returns List<UserPlaylist>
                .stream()
                .map(pl -> Map.of(
                        "id", pl.getId(),
                        "name", pl.getName(),
                        "isPublic", pl.isShare(),
                        "containsSong", pl.getSongs().stream()
                                .anyMatch(s -> s.getId().equals(songId)) // we'll pass songId later
                ))
                .collect(Collectors.toList());
        return ResponseEntity.ok(pls);
    }

    /**
     * DELETE /api/playlists/{playlistId}/songs/{songId}
     * Removes the specified song from the specified playlist.
     *
     * @param playlistId the playlist to modify
     * @param songId     the song to remove
     * @param principal  the authenticated user
     * @return 200 OK on success; 401 if not authenticated; 404 if song not found
     */
    @DeleteMapping("/{playlistId}/songs/{songId}")
    public ResponseEntity<?> removeSong(@PathVariable Long playlistId, @PathVariable Long songId,
            Principal principal) throws SongNotFoundException {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        userPlaylistService.removeSong(playlistId, songId);
        return ResponseEntity.ok().build();
    }

    /**
     * POST /api/playlists/createPlaylist
     * Creates a new playlist for the current user.
     * Expects JSON: { "name": "...", "isPublic": true }
     *
     * @param dto       the playlist creation payload
     * @param principal the authenticated user
     * @return 201 Created with the new playlist’s id, name, and visibility;
     *         401 if not authenticated; 400 if validation fails
     */
    @PostMapping("/createPlaylist")
    public ResponseEntity<?> createPlaylist(@Valid @RequestBody CreatePlaylistDto dto, Principal principal) {
        if (principal == null)
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        UserPlaylist pl = userPlaylistService.newPlaylist(
                principal.getName(),
                dto.isPublic(),
                dto.getName().trim());

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "id", pl.getId(),
                "name", pl.getName(),
                "isPublic", pl.isShare()));
    }

    /**
     * POST /api/playlists/{playlistId}/songs
     * Adds a song (by ID) to an existing playlist.
     * Expects JSON: { "songId": 42 }
     *
     * @param playlistId the playlist to update
     * @param dto        the song‐to‐add payload
     * @param principal  the authenticated user
     * @return 200 OK on success; 401 if not authenticated; 404 if song not found
     */
    @PostMapping("/{playlistId}/songs")
    public ResponseEntity<Void> addSong(@PathVariable Long playlistId, @Valid @RequestBody AddSongDto dto,
            Principal principal) throws SongNotFoundException {
        if (principal == null)
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        userPlaylistService.addSong(playlistId, dto.getSongId());
        return ResponseEntity.ok().build();
    }

    /**
     * DELETE /api/playlists/{playlistId}
     * Deletes the specified playlist entirely.
     *
     * @param playlistId the playlist to delete
     * @param principal  the authenticated user
     * @return 204 No Content on success; 401 if not authenticated
     */
    @DeleteMapping("/{playlistId}")
    public ResponseEntity<Void> deletePlaylist(@PathVariable Long playlistId, Principal principal) throws SongNotFoundException {
        if (principal == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        userPlaylistService.deletePlaylist(playlistId, principal.getName());
        return ResponseEntity.noContent().build();
    }
}