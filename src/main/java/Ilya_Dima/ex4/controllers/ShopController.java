package Ilya_Dima.ex4.controllers;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.core.io.Resource;

import Ilya_Dima.ex4.exceptions.AudioFileNotFoundException;
import Ilya_Dima.ex4.exceptions.PrincipalNotLoggedInException;
import Ilya_Dima.ex4.exceptions.SongNotFoundException;
import Ilya_Dima.ex4.models.Song;
import Ilya_Dima.ex4.models.User;
import Ilya_Dima.ex4.service.CategoryService;
import Ilya_Dima.ex4.service.PurchasedService;
import Ilya_Dima.ex4.service.SongService;
import Ilya_Dima.ex4.service.UserService;
import Ilya_Dima.ex4.utils.ShoppingCart;
import Ilya_Dima.ex4.utils.ToastMessage;
import lombok.AllArgsConstructor;

import org.springframework.web.bind.annotation.PostMapping;

/**
 * /Shop Controller, manages the applications Song shop.
 */
@Controller
@RequestMapping("/Shop")
@AllArgsConstructor
public class ShopController {

    final private SongService songService;
    final private UserService userService;
    final private PurchasedService purchasedService;
    final private CategoryService categoryService;
    final private ShoppingCart shoppingCart;

    /**
     * Inits the /Shop page with all the purchasable songs, with an option to
     * filter.
     * 
     * @param filterCategory Category to filter by.
     * @param model          Spring model
     * @param principal      Spring principal (user).
     * @return html/thyemeleaf page.
     * @throws PrincipalNotLoggedInException when the user doesnt exist.
     */
    @GetMapping({ "", "/" })
    public String shop(
            @RequestParam(required = false) String filterCategory,
            @RequestParam(required = false) String filterAuthor,
            Model model, Principal principal)
            throws PrincipalNotLoggedInException {

        List<Song> files = songService.filterByCategoryAndAuthor(filterCategory, filterAuthor, model);

        User user = userService.getByMail(principal.getName());
        if (user == null)
            throw new PrincipalNotLoggedInException();

        List<Long> purchasedIds = purchasedService.getAllPurchased(user.getId()).stream()
                .map(Song::getId)
                .toList();

        model.addAttribute("authors", songService.getAuthors());
        model.addAttribute("purchasedIds", purchasedIds);
        model.addAttribute("files", files);
        model.addAttribute("categories", categoryService.getCategoryStrings());
        model.addAttribute("cart", shoppingCart);
        return "shop";
    }

    /**
     * deletes a song from the store database.
     * !!! deleting a song also deletes it from the users that bought it.
     * consider hiding it instead. !!!
     * 
     * @param id id of the song to delete.
     * @return redirects back to the Shop.
     */
    @PostMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteSong(@PathVariable long id) {
        songService.deleteSong(id);
        shoppingCart.clear();
        return "redirect:/Shop";
    }

    /**
     * Plays an audio file for the user.
     * 
     * @param filename name of the file to play.
     * @return http response.
     * @throws AudioFileNotFoundException if audio not found in the db.
     */
    @GetMapping("audio/{filename:.+}")
    @ResponseBody
    public ResponseEntity<Resource> serveAudio(@PathVariable String filename)
            throws AudioFileNotFoundException {

        Resource file;
        file = songService.loadAsResource(filename);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, "audio/wav")
                .body(file);
    }

    /**
     * Adds a song to the cart.
     * 
     * @param id                 id of the song to add.
     * @param redirectAttributes Spring RedirectAttributes
     * @return redirects back to the Shop
     * @throws SongNotFoundException if song was not in the db.
     */
    @PostMapping("/cart/add/{id}")
    public String addToCart(@PathVariable Long id, RedirectAttributes redirectAttributes)
            throws SongNotFoundException {
        Song song = songService.getById(id);
        shoppingCart.addItem(song);
        redirectAttributes.addFlashAttribute("toast", new ToastMessage("Added to cart!", true));
        return "redirect:/Shop";
    }

    /**
     * Removes a song from the cart
     * 
     * @param id                 id of the song to remove
     * @param redirectAttributes Spring RedirectAttributes
     * @return redirects back to Shop.
     */
    @PostMapping("/cart/remove/{id}")
    public String removeFromCart(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        shoppingCart.removeItem(id);
        redirectAttributes.addFlashAttribute("toast", new ToastMessage("Removed from cart", true));
        return "redirect:/Shop";
    }

    /**
     * Adds all songs from the cart to UserPurchase database.
     * 
     * @param principal          Spring principal (the user).
     * @param redirectAttributes Spring RedirectAttributes
     * @return redirects back to Shop.
     */
    @PostMapping("/purchase")
    public String purchase(Principal principal, RedirectAttributes redirectAttributes) {
        String mail = principal.getName();
        User user = userService.getByMail(mail);
        userService.purchaseSongsInCart(user);

        redirectAttributes.addFlashAttribute("toast", new ToastMessage("Items added succesfully", true));
        shoppingCart.clear();
        return "redirect:/Shop";
    }
}
