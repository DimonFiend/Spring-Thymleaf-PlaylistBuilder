package Ilya_Dima.ex4.exceptions;

import org.springframework.data.crossstore.ChangeSetPersister.NotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Global exception handler for common exceptions across the whole project.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles Song not found exception, show an error in the Shop page.
     *
     * @param ex -
     * @param redirectAttributes -
     * @return - redirect:/Shop
     */
    @ExceptionHandler(SongNotFoundException.class)
    public String handleSongNotFound(SongNotFoundException ex, RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("shopError", ex.getMessage());
        return "redirect:/Shop";
    }

    /**
     * Handles NoResourceFoundException.
     *
     * @return corresponding html/thyemeleaf page.
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public String handleNoResource() {
        return "notFound";
    }

    /**
     * Handles all other exceptions that do not have handlers.
     * 
     * @param ex    the exception
     * @param model Spring Model.
     * @return corresponding html/thyemeleaf page.
     */
    @ExceptionHandler(Exception.class)
    public String handleGenericError(Exception ex, Model model) {
        model.addAttribute("msg", ex.getMessage());
        return "genericError";
    }

    /**
     * Handles AudioFileNotFoundException.
     *
     * @return Not found http code.
     */
    @ExceptionHandler(AudioFileNotFoundException.class)
    public ResponseEntity<Void> handleAudioFileNotFound() {
        return ResponseEntity.notFound().build();
    }

    /**
     * Handles PrincipalNotLoggedInException.
     * logges the user out and returns to login page.
     * 
     * @param ex the exception
     * @return corresponding html/thyemeleaf page.
     */
    @ExceptionHandler(PrincipalNotLoggedInException.class)
    public ModelAndView handleNotLoggedIn(PrincipalNotLoggedInException ex) {
        ModelAndView mav = new ModelAndView();
        mav.setViewName("login");
        mav.addObject("loginError", ex.getMessage());
        return mav;
    }

    /**
     * Handles AccessDeniedException.
     *
     * @return corresponding html/thyemeleaf page.
     */
    @ExceptionHandler(AccessDeniedException.class)
    public String handleAccessDenied() {
        return "redirect:/no-access";
    }

    /**
     * Handles NotFoundException.
     *
     * @return corresponding html/thyemeleaf page.
     */
    @ExceptionHandler(NotFoundException.class)
    public String handleNotFound() {
        return "redirect:/not-found";
    }
}
