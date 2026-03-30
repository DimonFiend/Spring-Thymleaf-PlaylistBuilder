package Ilya_Dima.ex4.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import Ilya_Dima.ex4.exceptions.PlaylistNotFoundException;
import Ilya_Dima.ex4.models.*;
import Ilya_Dima.ex4.utils.PlaylistComparators;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.data.crossstore.ChangeSetPersister.NotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import Ilya_Dima.ex4.exceptions.SongNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.util.StringUtils;


/**
 * Service layer for managing user playlists. Provides operations
 * for creating, updating, deleting playlists, adding/removing tracks,
 * handling likes and comments, and enforcing access control.
 */
@Service
@AllArgsConstructor
public class UserPlaylistService {
    private final ObjectMapper objectMapper;

    private UserRepository userRepository;

    private SongRepository songRepository;

    private UserPlaylistRepository userPlaylistRepository;

    private CommentRepository commentRepository;

    LikeRepository likeRepository;

    /**
     * Create a new playlist for the given user.
     *
     * @param userMail     email of the playlist owner
     * @param isPublic     whether the playlist is public
     * @param playlistName the desired playlist name
     * @return the persisted UserPlaylist entity
     * @throws IllegalStateException if the user cannot be found
     */
    public UserPlaylist newPlaylist(String userMail, Boolean isPublic, String playlistName) {
        User user = userRepository.findByMail(userMail);
        if (user == null) {
            throw new IllegalStateException("No user found with email: " + userMail);
        }

        UserPlaylist userPlaylist = new UserPlaylist();
        userPlaylist.setName(playlistName);
        userPlaylist.setLikes(0);
        userPlaylist.setShare(isPublic);
        userPlaylist.setUser(user);
        userPlaylistRepository.save(userPlaylist);
        return userPlaylist;
    }

    /**
     * Publish or unpublish an existing playlist.
     *
     * @param playlistID  ID of the playlist to update
     * @param setPublish  true to make public, false to make private
     * @throws PlaylistNotFoundException if no playlist with the given ID exists
     */
    public void publishPlaylist(Long playlistID, boolean setPublish) throws PlaylistNotFoundException {
        UserPlaylist playlist = userPlaylistRepository.findById(playlistID)
                .orElseThrow(() -> new PlaylistNotFoundException("Song not found")); // exception
        playlist.setShare(setPublish);
        userPlaylistRepository.save(playlist);
    }

    /**
     * @param query  optional free-text filter (matches name or owner, case-insensitive)
     * @param sort   optional sort key: "likes", "comments", "alpha", or "recent"
     *
     * @return - Sorted List of playlists by given sort filter
     */
    @SneakyThrows
    public List<PlaylistDto> getByShareDto(String query, String sort) {
        List<UserPlaylist> entities = userPlaylistRepository.findByShareTrue();

        Stream<PlaylistDto> stream = entities.stream()
                .map(this::toDto);

        // free-text filter
        if (StringUtils.hasText(query)) {
            String lc = query.toLowerCase();
            stream = stream.filter(dto ->
                    dto.getName().toLowerCase().contains(lc) ||
                            dto.getOwner().toLowerCase().contains(lc)
            );
        }

        Comparator<PlaylistDto> comparator = PlaylistComparators.byKey(sort);

        return stream
                .sorted(comparator)
                .collect(Collectors.toList());
    }

    /**
     * Find all playlists owned by a user.
     *
     * @param userName email of the owner
     * @return list of UserPlaylist
     */
    public List<UserPlaylist> getPlaylistsForUser(String userName) {
        User user = userRepository.findByMail(userName);
        return userPlaylistRepository.findByUser(user);
    }

    /**
     * Like a playlist on behalf of a user.
     * Does nothing if already liked.
     *
     * @param id    playlist ID
     * @param name  user email
     * @throws PlaylistNotFoundException if playlist doesn't exist
     */
    @Transactional
    public void like(Long id, String name) throws PlaylistNotFoundException {
        UserPlaylist playlist = userPlaylistRepository.findById(id)
                .orElseThrow(() -> new PlaylistNotFoundException("Playlist not found"));

        User user = userRepository.findByMail(name);

        if (likeRepository.existsByUserAndPlaylist(user, playlist))
            return; // user already likes this.

        UserLike like = new UserLike();
        like.setPlaylist(playlist);
        like.setUser(user);
        likeRepository.save(like);
    }

    /**
     * Remove a like from a playlist.
     *
     * @param id   playlist ID
     * @param name user email
     * @throws PlaylistNotFoundException if playlist not found
     */
    @Transactional
    public void unlike(Long id, String name) throws PlaylistNotFoundException {
        UserPlaylist playlist = userPlaylistRepository.findById(id)
                .orElseThrow(() -> new PlaylistNotFoundException("Song not found")); // same

        User user = userRepository.findByMail(name);

        likeRepository.deleteByUserAndPlaylist(user, playlist);
    }

    /**
     * Check if the current user may view a playlist review page.
     * Public playlists are always allowed; private only for owner.
     *
     * @param name  user email
     * @param id    playlist ID
     * @return true if access granted
     * @throws NotFoundException       if playlist does not exist
     * @throws AccessDeniedException   if user is not allowed
     */
    public boolean canAccessReview(String name, Long id) throws NotFoundException {
        if (!userPlaylistRepository.existsById(id)) {
            throw new NotFoundException();
        }

        UserPlaylist playlist = userPlaylistRepository.findById(id).get();
        if (playlist.isShare()) {
            return true;
        }

        if (!userRepository.findByMail(name).getUserPlaylist().contains(playlist)) {
            throw new AccessDeniedException("Access Denied.");
        }

        return true;
    }

    /**
     * Rename a playlist if the user is the owner.
     *
     * @param playlistId  ID to rename
     * @param newName     new playlist name
     * @param userMail    owner email
     * @throws PlaylistNotFoundException if not found
     * @throws AccessDeniedException     if not owner
     */
    @Transactional
    public void renamePlaylist(Long playlistId, String newName, String userMail)
            throws PlaylistNotFoundException, AccessDeniedException {

        UserPlaylist playlist = userPlaylistRepository.findById(playlistId)
                .orElseThrow(() -> new PlaylistNotFoundException("Playlist not found: " + playlistId));

        User user = userRepository.findByMail(userMail);
        if (!playlist.getUser().equals(user)) {
            throw new AccessDeniedException("You do not have permission to rename this playlist.");
        }

        playlist.setName(newName);
        userPlaylistRepository.save(playlist);
    }

    /**
     * Update the track ordering within a playlist.
     * Clears existing and replaces with given track IDs.
     *
     * @param playlistId playlist ID
     * @param trackIds   list of song IDs in desired order
     * @throws PlaylistNotFoundException if playlist or song missing
     */
    @Transactional
    public void updatePlaylistTracks(Long playlistId, List<Long> trackIds) throws PlaylistNotFoundException {
        UserPlaylist pl = userPlaylistRepository.findById(playlistId)
                .orElseThrow(() -> new PlaylistNotFoundException("Playlist not found: " + playlistId));

        List<Song> orderedSongs = new ArrayList<>();
        if (trackIds != null) {
            for (Long songId : trackIds) {
                Song song = songRepository.findById(songId)
                        .orElseThrow(() -> new PlaylistNotFoundException("Song not found: " + songId));
                orderedSongs.add(song);
            }
        }

        pl.getSongs().clear();
        pl.getSongs().addAll(orderedSongs);
        userPlaylistRepository.save(pl);
    }

    /**
     * Add a comment to a playlist.
     *
     * @param name    commenter email
     * @param id      playlist ID
     * @param comment comment text
     * @throws PlaylistNotFoundException if playlist missing
     */
    public void addComment(String name, Long id, String comment) throws PlaylistNotFoundException {
        Optional<UserPlaylist> playlist = userPlaylistRepository.findById(id);
        if (playlist.isEmpty()) {
            throw new PlaylistNotFoundException("Looks like the playlist got deleted.");
        }

        Comment newComment = new Comment();
        newComment.setMessage(comment);
        newComment.setUser(userRepository.findByMail(name));
        newComment.setPlaylist(playlist.get());

        commentRepository.save(newComment);
    }

    /**
     * Delete a comment by its ID.
     *
     * @param id comment ID to delete
     */
    @Transactional
    public void deleteComment(Long id) {
        commentRepository.deleteById(id);
    }

    /**
     * Check if a user has liked a given playlist.
     */
    public boolean userLikesPlaylistId(User currentUser, Long playlistId) {
        return likeRepository.existsByUserAndPlaylistId(currentUser, playlistId);
    }

    /**
     * Add a song to a playlist.
     *
     * @param plId    playlist ID
     * @param songId  song ID to add
     * @throws PlaylistNotFoundException if playlist missing
     * @throws SongNotFoundException     if song missing
     */
    @Transactional
    public void addSong(Long plId, Long songId) throws PlaylistNotFoundException, SongNotFoundException {
        UserPlaylist userPlaylist = userPlaylistRepository.findById(plId)
                .orElseThrow(() -> new PlaylistNotFoundException("Playlist not found"));

        Song song = songRepository.findById(songId).orElseThrow(() -> new SongNotFoundException("Song not found"));
        userPlaylist.getSongs().add(song);
        userPlaylistRepository.save(userPlaylist);
    }

    /**
     * Remove a song from a playlist.
     */
    @Transactional
    public void removeSong(Long plId, Long songId) throws SongNotFoundException {
        UserPlaylist pl = userPlaylistRepository.findById(plId)
                .orElseThrow(() -> new PlaylistNotFoundException("Playlist not found"));
        Song song = songRepository.findById(songId)
                .orElseThrow(() -> new SongNotFoundException("Song not found"));
        pl.getSongs().remove(song);
        userPlaylistRepository.save(pl);
    }

    /**
     * Delete an entire playlist (if owner).
     */
    @Transactional
    public void deletePlaylist(Long playlistId, String userMail) throws AccessDeniedException, SongNotFoundException {
        User user = userRepository.findByMail(userMail);

        UserPlaylist playlist = userPlaylistRepository.findById(playlistId).orElseThrow(
                () -> new SongNotFoundException("Playlist not found"));

        if (!playlist.getUser().equals(user)) {
            throw new AccessDeniedException("Access Denied.");
        }

        commentRepository.deleteAllByPlaylistId(playlistId);
        likeRepository.deleteAllByPlaylistId(playlistId);
        userPlaylistRepository.delete(playlist);
    }


    /**
     * Get all playlists of a user as DTOs.
     */
    public List<PlaylistDto> getPlaylistDtosForUser(String userMail){
        User user = userRepository.findByMail(userMail);
        return userPlaylistRepository.findByUser(user).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Get a single playlist DTO by ID.
     */
    public PlaylistDto getPlaylistDtoById(Long id) throws PlaylistNotFoundException{
        UserPlaylist pl = userPlaylistRepository.findById(id)
                .orElseThrow(() -> new PlaylistNotFoundException("Playlist not found: " + id));

        return toDto(pl);
    }

    /**
     * Convert entity to DTO, including JSON encoding of URLs.
     */
    private PlaylistDto toDto(UserPlaylist pl) {
        PlaylistDto dto = new PlaylistDto();
        dto.setId(pl.getId());
        dto.setName(pl.getName());
        dto.setShare(pl.isShare());
        dto.setOwner(pl.getUser().getName());
        dto.setLikes(likeRepository.countByPlaylistId(pl.getId()));
        dto.setCommentsCount(commentRepository.countByPlaylistId(pl.getId()));
        dto.setCreatedAt(pl.getCreatedAt());
        List<Song> songs = pl.getSongs();

        dto.setTrackIds(songs.stream().map(Song::getId).toList());
        dto.setTrackUrls(songs.stream().map(s -> "/Shop/audio/" + s.getFilename())
                        .toList());

        dto.setTrackArtists(songs.stream().map(Song::getSongAuthor).toList());
        dto.setTrackTitles(songs.stream().map(Song::getSongName).toList());

        // serialize JSON
        try {
            dto.setTracksJson(objectMapper.writeValueAsString(dto.getTrackUrls()));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize track URLs", e);
        }
        return dto;
    }

    /**
     * Fetch comments for a playlist.
     */
    public List<Comment> getCommentsById(Long id) {
        return commentRepository.findAllByPlaylistId(id);
    }

    /**
     * Fetch playlists liked by a user (excluding own and only shared).
     */
    public List<PlaylistDto> getLikedPlaylistDtosForUser(String userMail){
        User me = userRepository.findByMail(userMail);
        List<UserLike> likes = likeRepository.findAllByUser(me);

        return likes.stream().map(UserLike::getPlaylist)
                .filter(pl -> !pl.getUser().equals(me))
                .filter(UserPlaylist::isShare)
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Update name, tracks, and visibility in one operation.
     */
    @Transactional
    public void updatePlaylist(Long playlistId, PlaylistForm form, String userMail){
        renamePlaylist(playlistId, form.getName().trim(), userMail);
        updatePlaylistTracks(playlistId, form.getTrackIds());

        boolean isPublic = Boolean.TRUE.equals(form.getShare());
        publishPlaylist(playlistId, isPublic);
    }

    /**
     * Check ownership of a playlist.
     */
    public boolean isOwner(Long plId, String userMail) {
        return userPlaylistRepository.findById(plId)
                .map(pl -> pl.getUser().getMail().equals(userMail))
                .orElse(false);
    }
}
