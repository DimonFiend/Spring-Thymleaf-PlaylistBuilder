package Ilya_Dima.ex4.controllers;

import Ilya_Dima.ex4.exceptions.PrincipalNotLoggedInException;
import Ilya_Dima.ex4.models.User;
import Ilya_Dima.ex4.models.UserDto;
import Ilya_Dima.ex4.service.PurchasedService;
import Ilya_Dima.ex4.service.UserService;
import Ilya_Dima.ex4.utils.Author;
import Ilya_Dima.ex4.utils.ToastMessage;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;

import java.security.Principal;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Main entry‐point controller for core site flows:
 * <ul>
 *   <li>Redirects root ("/") to the user’s playlist page.</li>
 *   <li>Handles login page display and error messaging.</li>
 *   <li>Shows the user’s purchased songs.</li>
 *   <li>Registers new users.</li>
 *   <li>Displays an “About” page with project authors.</li>
 * </ul>
 */
@Controller
@AllArgsConstructor
public class MainController {

    private final UserService userService;
    private final PurchasedService purchasedService;

    /**
     * Landing page. Ensures the user is logged in, then
     * redirects to their playlist overview.
     *
     * @param principal represents the currently authenticated principal
     * @throws PrincipalNotLoggedInException if no user found for the given principal
     * @return a redirect to “/Playlist”
     */
    @GetMapping({ "", "/" })
    public String index(Principal principal) throws PrincipalNotLoggedInException {
        User user = userService.getByMail(principal.getName());
        if (user == null)
            throw new PrincipalNotLoggedInException();
        return "redirect:/Playlist";
    }

    /**
     * Login form endpoint.
     * If Spring Security has flagged a login error, display a message.
     *
     * @param error optional request param present if login failed
     * @param model Spring MVC model to pass attributes to the view
     * @return the “login” Thymeleaf template
     */
    @GetMapping("/login")
    public String login(@RequestParam(value = "error", required = false) String error, Model model) {
        if (error != null) {
            model.addAttribute("loginError", "Invalid username or password");
        }
        return "login";
    }

    /**
     * Shows the list of songs the current user has purchased.
     *
     * @param principal current security principal
     * @param model     Spring MVC model
     * @throws PrincipalNotLoggedInException if user lookup fails
     * @return the “purchased” Thymeleaf template
     */
    @GetMapping("/Purchased")
    public String purchased(Principal principal, Model model) throws PrincipalNotLoggedInException {
        User user = userService.getByMail(principal.getName());
        if (user == null)
            throw new PrincipalNotLoggedInException();

        model.addAttribute("favoriteSongs", purchasedService.getAllPurchased(user.getId()));
        return "purchased";
    }

    /**
     * Display the user‐registration form.
     *
     * @param model Spring MVC model
     * @return the “register” Thymeleaf template
     */
    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("User", new UserDto());
        return "register";
    }

    /**
     * Process new user registration.
     * <p>
     * Performs JSR-303 validation on the submitted UserDto;
     * if there are errors, redisplay the form.
     * On success, delegate to the service and show a success toast.
     * </p>
     *
     * @param userDto            the form‐backing bean
     * @param result             holds any validation errors
     * @param redirectAttributes for passing flash messages
     * @return redirect to “/login” on success, or back to “register” on validation failure
     */
    @PostMapping("/newUser")
    public String registerNewUser(@Valid @ModelAttribute("User") UserDto userDto,
            BindingResult result, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "register";
        }

        userService.registerNewUser(userDto);
        redirectAttributes.addFlashAttribute("toast", new ToastMessage("Registration successful!", true));
        return "redirect:/login";
    }

    /**
     * “About” page showing project authors.
     *
     * @param model Spring MVC model
     * @return the “about” Thymeleaf template
     */
    @GetMapping("/About")
    public String about(Model model) {
        List<Author> authors = List.of(
                new Author("Ilya Kirshtein", "323299362", "ilyaki@edu.jmc.ac.il"),
                new Author("Dima Nikonov", "324656362", "dimaku@edu.jmc.ac.il"));
        model.addAttribute("authors", authors);
        return "about";
    }
}
