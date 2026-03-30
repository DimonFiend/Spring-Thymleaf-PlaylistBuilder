package Ilya_Dima.ex4.controllers;

import org.springframework.web.bind.annotation.*;
import lombok.AllArgsConstructor;
import Ilya_Dima.ex4.models.LikeRepository;
import Ilya_Dima.ex4.service.UserPlaylistService;

import java.security.Principal;
import java.util.Map;

/**
 * REST API controller under `/Community/api` for toggling likes on playlists.
 * <p>
 * Provides endpoints to like and unlike a shared playlist without a full page refresh,
 * returning the updated like count in JSON.
 * </p>
 */
@RestController
@AllArgsConstructor
@RequestMapping("/Community/api")
public class CommunityApiController {

    private final UserPlaylistService userPlaylistService;
    private final LikeRepository likeRepository;

    /**
     * Like a playlist.
     *
     * @param id the ID of the playlist to like
     * @param p  the authenticated principal (automatically provided by Spring Security)
     * @return a map containing the updated like count and liked status
     */
    @PostMapping("/like/{id}")
    @ResponseBody
    public Map<String,Object> apiLike(@PathVariable Long id, Principal p){
        userPlaylistService.like(id, p.getName());
        int newCount = likeRepository.countByPlaylistId(id);
        return Map.of("likes", newCount, "liked", true);
    }

    /**
     * Unlike a playlist.
     *
     * @param id the ID of the playlist to unlike
     * @param p  the authenticated principal
     * @return a map containing the updated like count and liked status
     */
    @PostMapping("/unlike/{id}")
    @ResponseBody
    public Map<String,Object> apiUnlike(@PathVariable Long id, Principal p){
        userPlaylistService.unlike(id, p.getName());
        int newCount = likeRepository.countByPlaylistId(id);
        return Map.of("likes", newCount, "liked", false);
    }
}
