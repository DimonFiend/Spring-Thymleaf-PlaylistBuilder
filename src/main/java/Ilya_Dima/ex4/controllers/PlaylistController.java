package Ilya_Dima.ex4.controllers;

import java.security.Principal;
import java.util.List;

import Ilya_Dima.ex4.exceptions.PlaylistNotFoundException;
import Ilya_Dima.ex4.exceptions.SongNotFoundException;
import Ilya_Dima.ex4.models.PlaylistDto;
import Ilya_Dima.ex4.models.PlaylistForm;
import Ilya_Dima.ex4.service.UserService;
import Ilya_Dima.ex4.utils.ToastMessage;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import Ilya_Dima.ex4.service.UserPlaylistService;
import lombok.AllArgsConstructor;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Main controller for creating, listing, editing and deleting user playlists.
 * All routes are under `/Playlist`.
 */
@Controller
@AllArgsConstructor
@RequestMapping("/Playlist")
public class PlaylistController {

    private final UserPlaylistService userPlaylistService;
    private final UserService userService;

    /**
     * GET  /Playlist
     *      /Playlist/
     * Shows the list of playlists owned by the current user, plus those they've liked.
     * Also injects the user's display name for a personalized welcome.
     *
     * @param model     the model to render
     * @param principal the currently authenticated user
     * @return the Thymeleaf template `playlist-list`
     */
    @GetMapping({ "", "/" })
    public String listPlaylists(Model model, Principal principal){
        List<PlaylistDto> liked = userPlaylistService.getLikedPlaylistDtosForUser(principal.getName());
        model.addAttribute("likedPlaylists", liked);
        model.addAttribute("username", userService.getByMail(principal.getName()).getName());
        model.addAttribute("playlists", userPlaylistService.getPlaylistDtosForUser(principal.getName()));
        return "playlist-list";
    }

    /**
     * POST /Playlist/create
     * Creates a new playlist from the submitted form. If the name is blank,
     * sets an error flash attribute; otherwise, persists and shows a success toast.
     *
     * @param form       the submitted playlist form
     * @param principal  the current user
     * @param ra         redirect attributes to carry flash messages
     * @return redirect back to the playlist list
     */
    @PostMapping("/create")
    public String create(@ModelAttribute PlaylistForm form,
            Principal principal,
            RedirectAttributes ra) {
        if (form.getName().isBlank()) {
            ra.addFlashAttribute("error", "Name must not be blank");
        } else {
            boolean isPublic = Boolean.TRUE.equals(form.getShare());
            userPlaylistService.newPlaylist(principal.getName(), isPublic, form.getName().trim());
            ra.addFlashAttribute("toast", new ToastMessage("Created!", true));
        }
        return "redirect:/Playlist";
    }

    /**
     * GET /Playlist/edit/{id}
     * Shows the edit page for a single playlist, if the current user owns it.
     *
     * @param id         playlist ID
     * @param model      model for view rendering
     * @param principal  current user
     * @return edit form or redirect if not owner
     * @throws PlaylistNotFoundException if playlist doesn't exist
     */
    @GetMapping("/edit/{id}")
    public String editPlaylist(@PathVariable Long id, Model model, Principal principal) throws Exception {
        PlaylistDto dto = userPlaylistService.getPlaylistDtoById(id);

        if (!userPlaylistService.isOwner(id, principal.getName())) {
            return "redirect:/Playlist";
        }

        model.addAttribute("playlist", dto);
        return "playlist-edit";
    }

    /**
     * PUT /Playlist/edit/{id}
     * Processes the edit form submission. Validates that the name is non-blank,
     * then delegates to service to update name, tracks, and visibility.
     *
     * @param id         playlist ID
     * @param form       submitted form
     * @param principal  current user
     * @param ra         redirect attributes
     * @return redirect back to list or back to edit on validation error
     * @throws PlaylistNotFoundException if playlist not found
     */
    @PutMapping("/edit/{id}")
    public String updatePlaylist(@PathVariable Long id, @ModelAttribute PlaylistForm form,
            Principal principal, RedirectAttributes ra) {
        if (form.getName().isBlank()) {
            ra.addFlashAttribute("error", "Playlist name must not be blank");
            return "redirect:/Playlist/edit/" + id;
        }

        userPlaylistService.updatePlaylist(id, form, principal.getName());

        ra.addFlashAttribute("toast", new ToastMessage("Playlist updated!", true));
        return "redirect:/Playlist";
    }

    /**
     * DELETE /Playlist/edit/{id}
     * Deletes the specified playlist (and all its associations) if the current
     * user is the owner.
     *
     * @param id         playlist ID
     * @param principal  current user
     * @param re         redirect attributes
     * @return redirect back to playlist list
     * @throws SongNotFoundException if playlist not found
     */
    @DeleteMapping("/edit/{id}")
    public String deletePlaylist(@PathVariable Long id, Principal principal,
            RedirectAttributes re) throws SongNotFoundException {
        userPlaylistService.deletePlaylist(id, principal.getName());
        re.addFlashAttribute("toast", new ToastMessage("Playlist deleted", true));
        return "redirect:/Playlist";
    }

    /**
     * POST /Playlist/unlike/{id}
     * Removes the current user's like from the given playlist.
     *
     * @param id        playlist ID
     * @param principal current user
     * @return redirect back to playlist list
     */
    @PostMapping("/unlike/{id}")
    public String unlikePlaylist(@PathVariable Long id, Principal principal)
    {
        userPlaylistService.unlike(id, principal.getName());
        return "redirect:/Playlist";
    }

    /**
     * Catches any PlaylistNotFoundException thrown within this controller
     * and redirects back to the list with an error message.
     */
    @ExceptionHandler(PlaylistNotFoundException.class)
    public String handleNotFound(PlaylistNotFoundException ex,
                                 RedirectAttributes ra) {
        ra.addFlashAttribute("error", ex.getMessage());
        return "redirect:/Playlist";
    }
}
