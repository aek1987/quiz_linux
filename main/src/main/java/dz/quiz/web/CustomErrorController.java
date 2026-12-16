package dz.quiz.web;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

@Controller
public class CustomErrorController implements ErrorController {

    @RequestMapping({"/error", "/error/500.html"})
    public ModelAndView handleError(HttpServletRequest request) {
        String code = request.getParameter("code");
        if (code != null) {
            return switch (code) {
                case "401" -> new ModelAndView("forward:/error/401.html");
                case "403" -> new ModelAndView("forward:/error/403.html");
                case "404" -> new ModelAndView("forward:/error/404.html");
                default -> internalServerError(request);
            };
        }

        Object statusCode = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        if (statusCode != null) {
            return switch (Integer.parseInt(statusCode.toString())) {
                case 401 -> new ModelAndView("forward:/error/401.html");
                case 403 -> new ModelAndView("forward:/error/403.html");
                case 404 -> new ModelAndView("forward:/error/404.html");
                default -> internalServerError(request);
            };
        }
        return internalServerError(request);
    }

    private ModelAndView internalServerError(HttpServletRequest request) {
        Throwable exception = (Throwable) request.getAttribute(RequestDispatcher.ERROR_EXCEPTION);
        String message = exception == null ? null : exception.getMessage();
        if (message == null || message.isBlank()) {
            Object dispatcherMessage = request.getAttribute(RequestDispatcher.ERROR_MESSAGE);
            message = dispatcherMessage == null || dispatcherMessage.toString().isBlank()
                    ? "The server could not complete this request."
                    : dispatcherMessage.toString();
        }

        List<String> causes = new ArrayList<>();
        var seen = Collections.newSetFromMap(new IdentityHashMap<Throwable, Boolean>());
        Throwable cause = exception == null ? null : exception.getCause();
        while (cause != null && causes.size() < 12 && seen.add(cause)) {
            String causeMessage = cause.getMessage();
            causes.add(cause.getClass().getName() + (causeMessage == null || causeMessage.isBlank() ? "" : ": " + causeMessage));
            cause = cause.getCause();
        }
        if (exception != null && causes.isEmpty()) causes.add(exception.getClass().getName());

        ModelAndView view = new ModelAndView("error/500");
        view.setStatus(HttpStatus.INTERNAL_SERVER_ERROR);
        view.addAllObjects(Map.of("exceptionMessage", message, "exceptionCauses", causes));
        return view;
    }
}
