package Ilya_Dima.ex4.controllers;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import Ilya_Dima.ex4.exceptions.SongAlreadyExistsException;
import Ilya_Dima.ex4.exceptions.SongUploadFailedException;
import Ilya_Dima.ex4.service.CategoryService;
import Ilya_Dima.ex4.service.SongService;
import Ilya_Dima.ex4.service.UserService;
import Ilya_Dima.ex4.utils.ToastMessage;
import lombok.AllArgsConstructor;

/**
 * Admin Controller, manages the Admin page of the application.
 * Only ROLE_ADMIN users can access this page.
 */
@Controller
@RequestMapping("/Admin")
@PreAuthorize("hasRole('ADMIN')")
@AllArgsConstructor
public class AdminController {

    private final UserService userService;
    private final SongService songService;
    private final CategoryService categoryService;

    /**
     * loads the main admin page, which is Song editing.
     * 
     * @param model Spring Model.
     * @return html/thyemeleaf page.
     */
    @GetMapping({ "/files", "", "/" })
    public String files(Model model) {
        model.addAttribute("title", "WAV Files");
        model.addAttribute("categories", categoryService.getCategoryStrings());
        model.addAttribute("files", songService.getAllSongs());
        return "admin";
    }

    /**
     * loads the categores page, to add/remove categories (genres).
     * 
     * @param model Spring Model.
     * @return html/thyemeleaf page.
     */
    @GetMapping("/categories")
    public String categories(Model model) {
        model.addAttribute("title", "Categories");
        model.addAttribute("categories", categoryService.getCategoryStrings());
        return "adminCategories";
    }

    /**
     * loads the users managing page, to change users roles.
     * 
     * @param model Spring Model.
     * @return html/thyemeleaf page.
     */
    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("title", "Users");
        model.addAttribute("Users", userService.findAll());
        model.addAttribute("Roles", userService.findAllRoles());
        return "adminUsers";
    }

    /**
     * Adds a category to the category database.
     * 
     * @param name               name of the category to add.
     * @param redirectAttributes Spring RedirectAttributes.
     * @return redirects back to Admin/categories.
     */
    @PostMapping("/category/add")
    public String addCategory(@RequestParam String name, RedirectAttributes redirectAttributes) {
        categoryService.newCategory(name);
        redirectAttributes.addFlashAttribute("toast", new ToastMessage("Category added succesfully", true));
        return "redirect:/Admin/categories";
    }

    /**
     * Deletes a category from the category database.
     * 
     * @param name               name of the category to delete.
     * @param redirectAttributes Spring RedirectAttributes.
     * @return redirects back to Admin/categories.
     */
    @PostMapping("/category/delete")
    public String deleteCategory(@RequestParam String name, RedirectAttributes redirectAttributes) {
        categoryService.deleteByName(name);
        redirectAttributes.addFlashAttribute("toast", new ToastMessage("Category deleted succesfully", true));
        return "redirect:/Admin/categories";
    }

    /**
     * Deletes a song from the Song database.
     * 
     * @param id                 id of the song to delete.
     * @param redirectAttributes Spring RedirectAttributes.
     * @return redirects back to Admin/.
     */
    @PostMapping("/delete/{id}")
    public String deleteSong(@PathVariable long id, RedirectAttributes redirectAttributes) {
        songService.deleteSong(id);
        redirectAttributes.addFlashAttribute("toast", new ToastMessage("File deleted succesfully", true));
        return "redirect:/Admin";
    }

    /**
     * Uploads a song file to the Song database.
     * 
     * @param file               bytes of data.
     * @param category           category (genre) of the song.
     * @param songName           name of the song.
     * @param authorName         author of the song.
     * @param redirectAttributes Spring RedirectAttributes.
     * @return redirects back to Admin
     * @throws SongUploadFailedException  if upload failed.
     * @throws SongAlreadyExistsException if song already in the db.
     */
    @PostMapping("/upload")
    public String newSong(@RequestParam MultipartFile file,
            @RequestParam("category") String category,
            @RequestParam("songName") String songName,
            @RequestParam("authorName") String authorName,
            RedirectAttributes redirectAttributes)
            throws SongUploadFailedException, SongAlreadyExistsException {

        songService.addSong(file, category, songName, authorName);
        redirectAttributes.addFlashAttribute("toast", new ToastMessage("File uploaded succesfully", true));
        return "redirect:/Admin";
    }

    /**
     * Toggles whether to show a song in the shop or hide it.
     * 
     * @param id id of the song to show/hide.
     * @return redirects back to Admin.
     */
    @PostMapping("/toggleShow/{id}")
    public String toggleShow(@PathVariable long id) {
        songService.toggleShow(id);
        return "redirect:/Admin";
    }

    /**
     * Updates the role of a user.
     * 
     * @param userId  id of the user to update.
     * @param newRole new role of the user.
     * @return redirects back to Admin/user.
     */
    @PostMapping("/update-role")
    public String updateRole(@RequestParam Long userId,
            @RequestParam String newRole) {
        userService.updateRole(userId, newRole);
        return "redirect:/Admin/users";
    }

    /**
     * Handles song already exists exception, shows an error in the Shop page.
     * 
     * @param ex -
     * @param redirectAttributes -
     * @return - Redirection to Admin page
     */
    @ExceptionHandler(SongAlreadyExistsException.class)
    public String handleSongExists(SongAlreadyExistsException ex, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("Error", ex.getMessage());
        return "redirect:/Admin";
    }

    /**
     * Handles song already exists exception, shows an error in the Shop page.
     * 
     * @param ex -
     * @param redirectAttributes -
     * @return - Redirection to Admin page
     */
    @ExceptionHandler(SongUploadFailedException.class)
    public String handleUploadFail(SongUploadFailedException ex, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("Error", ex.getMessage());
        return "redirect:/Admin";
    }
}
