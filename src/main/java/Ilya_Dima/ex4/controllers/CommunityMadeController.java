package Ilya_Dima.ex4.controllers;

import java.security.Principal;
import java.util.List;

import Ilya_Dima.ex4.models.PlaylistDto;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.data.crossstore.ChangeSetPersister.NotFoundException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import Ilya_Dima.ex4.models.LikeRepository;
import Ilya_Dima.ex4.models.User;
import Ilya_Dima.ex4.service.UserPlaylistService;
import Ilya_Dima.ex4.service.UserService;
import lombok.AllArgsConstructor;

/**
 * Controller for community-shared playlists.
 * <p>
 * - GET  /Community         → list all public playlists
 * - POST /Community/like/{id}   → like a playlist
 * - POST /Community/unlike/{id} → unlike a playlist
 * - GET  /Community/{id}    → view a single playlist with comments
 * - POST /Community/{id}/comment      → add a comment
 * - POST /Community/{playlistId}/deleteComment/{commentId}
 *   → delete a comment (admin/moderator only)
 * </p>
 */
@Controller
@RequestMapping("/Community")
@AllArgsConstructor
public class CommunityMadeController {

    private final UserPlaylistService userPlaylistService;
    private final UserService userService;
    private final LikeRepository likeRepository;

    /**
     * Show the community page with all publicly shared playlists.
     *
     * @param model     Spring MVC model for passing data to the view
     * @param principal currently authenticated user
     * @return Thymeleaf template name "community"
     */
    @GetMapping({ "", "/" })
    public String community(Model model, Principal principal,
            @RequestParam(value="q",     required=false) String query,
            @RequestParam(value="sort",  required=false) String sort)
    {
        User currentUser = userService.getByMail(principal.getName());

        // fetch + filter + sort in one shot
        List<PlaylistDto> dtos = userPlaylistService.getByShareDto(query, sort);

        // update likes & “liked” flag
        for (PlaylistDto dto : dtos) {
            dto.setLikes(likeRepository.countByPlaylistId(dto.getId()));
            dto.setLiked(userPlaylistService.userLikesPlaylistId(currentUser, dto.getId()));
        }

        model.addAttribute("publicPlaylists", dtos);
        model.addAttribute("q",     query);
        model.addAttribute("sort",  sort);

        return "community";
    }

    /**
     * Like a shared playlist (simple POST, then redirect back to listing).
     *
     * @param id        playlist ID to like
     * @param principal currently authenticated user
     * @return redirect back to /Community
     */
    @PostMapping("/like/{id}")
    public String like(@PathVariable Long id, Principal principal){
        userPlaylistService.like(id, principal.getName());
        return "redirect:/Community";
    }

    /**
     * Unlike a previously liked playlist.
     *
     * @param id        playlist ID to unlike
     * @param principal currently authenticated user
     * @return redirect back to /Community
     */
    @PostMapping("/unlike/{id}")
    public String unlike(@PathVariable Long id, Principal principal){
        userPlaylistService.unlike(id, principal.getName());
        return "redirect:/Community";
    }

    /**
     * View the detail page for a single shared playlist, including its comments.
     * <p>
     * Checks access (public vs. owner) before rendering.
     * </p>
     *
     * @param id        playlist ID
     * @param principal current user
     * @param model     MVC model
     * @return Thymeleaf template "playlistReview" or redirect if access denied
     * @throws NotFoundException if playlist does not exist
     * @throws JsonProcessingException if JSON serialization fails for the DTO
     */
    @GetMapping("/{id}")
    public String playlistReview(@PathVariable Long id, Principal principal, Model model)
            throws NotFoundException, JsonProcessingException {
        if (!userPlaylistService.canAccessReview(principal.getName(), id)) {
            return "redirect:/Community";
        }

        User currentUser = userService.getByMail(principal.getName());
        PlaylistDto dto = userPlaylistService.getPlaylistDtoById(id);
        dto.setLikes( likeRepository.countByPlaylistId(id) );
        dto.setLiked( userPlaylistService.userLikesPlaylistId(currentUser, id) );

        model.addAttribute("playlist", dto);
        model.addAttribute("comments", userPlaylistService.getCommentsById(id));
        return "playlistReview";
    }

    /**
     * Post a new comment under a playlist.
     *
     * @param id          playlist ID
     * @param commentText text of the comment
     * @param principal   current user
     * @return redirect back to the same playlist page
     */
    @PostMapping("/{id}/comment")
    public String newComment(@PathVariable Long id, @RequestParam String commentText, Principal principal)
    {
        userPlaylistService.addComment(principal.getName(), id, commentText);
        return "redirect:/Community/" + id;
    }

    /**
     * Delete a comment. Only users with ROLE_ADMIN or ROLE_MODERATOR may perform this action.
     *
     * @param commentId  ID of the comment to remove
     * @param playlistId ID of the playlist containing the comment
     * @return redirect back to the playlist page
     */
    @PostMapping("/{playlistId}/deleteComment/{commentId}")
    @PreAuthorize("hasRole('ROLE_ADMIN') or hasRole('ROLE_MODERATOR')")
    public String deleteComment(@PathVariable Long commentId, @PathVariable Long playlistId)
    {
        userPlaylistService.deleteComment(commentId);
        return "redirect:/Community/" + playlistId;
    }
}
