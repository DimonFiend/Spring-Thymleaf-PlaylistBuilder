package Ilya_Dima.ex4.controllers;

import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.boot.web.servlet.error.ErrorAttributes;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.context.request.ServletWebRequest;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.ui.Model;
import java.util.Map;

/**
 * A Spring MVC {@link ErrorController} that handles all errors forwarded to “/error.”
 * <p>
 * It extracts the default error attributes (timestamp, status, message, path, etc.)
 * and renders them in a Thymeleaf template named “defaultError.”
 * </p>
 */
@Controller
public class CustomErrorController implements ErrorController {

    private static final String ERROR_PATH = "/error";

    private final ErrorAttributes errorAttributes;

    /**
     * Constructor injection of {@link ErrorAttributes}.
     *
     * @param errorAttributes the bean that exposes error details for a given request
     */
    public CustomErrorController(ErrorAttributes errorAttributes) {
        this.errorAttributes = errorAttributes;
    }

    /**
     * Handle all GET (and POST, etc.) requests to “/error.”
     * <p>
     * Retrieves the default error attributes, then populates the model with:
     * <ul>
     *   <li>timestamp: when the error occurred</li>
     *   <li>status: HTTP status code</li>
     *   <li>error: standard error phrase</li>
     *   <li>message: detailed message (if any)</li>
     *   <li>path: the original request path</li>
     * </ul>
     * Finally returns the logical view name `defaultError`.
     * </p>
     *
     * @param request the current HTTP servlet request
     * @param model   Spring MVC model to expose attributes to the view
     * @return the name of the Thymeleaf error template: "defaultError"
     */
    @RequestMapping(ERROR_PATH)
    public String handleError(HttpServletRequest request, Model model) {
        ServletWebRequest webRequest = new ServletWebRequest(request);
        Map<String, Object> attrs = errorAttributes.getErrorAttributes(
                webRequest,
                ErrorAttributeOptions.of(
                        ErrorAttributeOptions.Include.MESSAGE,
                        ErrorAttributeOptions.Include.BINDING_ERRORS));

        model.addAttribute("timestamp", attrs.get("timestamp"));
        model.addAttribute("status",    attrs.get("status"));
        model.addAttribute("error",     attrs.get("error"));
        model.addAttribute("message",   attrs.get("message"));
        model.addAttribute("path",      attrs.get("path"));

        return "defaultError";
    }
}