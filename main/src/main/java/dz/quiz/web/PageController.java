package dz.quiz.web;

import dz.quiz.service.dto.PageDto;
import dz.quiz.service.dto.UserInfoDto;
import dz.quiz.service.JwtSessionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.Cookie;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.util.StreamUtils;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping
public class PageController {

    private final JwtSessionService jwtSessionService;

    public PageController(JwtSessionService jwtSessionService) {
        this.jwtSessionService = jwtSessionService;
    }

    // ✅ Example: later load from DB/service
    private static final List<PageDto> PAGES = List.of(
            // new PageDto("dashboard", "/home.html", "ROLE_USER"),
            new PageDto("home", "/home.html", "ROLE_USER"),
            new PageDto("login", "/login/login.html", "PUBLIC"),
            new PageDto("loader", "loader.html", "PUBLIC"),
            new PageDto("admin", "/admin/dashboard", "ROLE_ADMIN"));

    // Root (loader)
    @GetMapping("/l")
    public ModelAndView loadRoot() {
        return new ModelAndView("forward:/loader.html");
    }

    @GetMapping("/")
    public ModelAndView loadApplicationEntry() {
        return new ModelAndView("forward:/loader.html");
    }

    @GetMapping("/home")
    public ModelAndView loadHome() {
        return new ModelAndView("forward:/app/index.html");
    }

    @GetMapping("/admin")
    public ModelAndView loadAdminLogin() {
        return new ModelAndView("forward:/app/admin/login.html");
    }

    @GetMapping("/admin/dashboard")
    public ModelAndView loadAdminDashboard(HttpServletRequest request) {
        String token = findSessionToken(request);
        if (token != null && !token.isBlank()) {
            try {
                UserInfoDto user = jwtSessionService.verifyAndCreateSession(token);
                if (user.getAuthorities() != null && user.getAuthorities().contains("ROLE_ADMIN")) {
                    return new ModelAndView("forward:/app/index.html");
                }
            } catch (Exception ignored) {
                // Invalid or expired sessions return to the dedicated professor sign-in page.
            }
        }
        return new ModelAndView("redirect:/admin");
    }

    /** Clean public URLs for the COD navigation; the legacy iframe URLs remain supported. */
    @GetMapping({"/cod", "/cod/accueil"})
    public ModelAndView codHome() { return codPage("Dashboard-Home.html", null); }

    @GetMapping("/cod/analyses/rendement")
    public ModelAndView codRendement() { return codPage("Rendement-Explorer.html", null); }

    @GetMapping("/cod/analyses/saisies-par-produit")
    public ModelAndView codProductAnalysis() { return codPage("dashboard-viewer.html", null); }


    @GetMapping("/cod/cartes/saisies")
    public ModelAndView codSeizureMap() { return codPage("poi-management.html", null); }

    @GetMapping("/cod/cartes/detections")
    public ModelAndView codDetectionMap() { return codPage("traffic-routes.html", "heatmap"); }

    @GetMapping("/cod/cartes/itineraires")
    public ModelAndView codRoutes() { return codPage("traffic-routes.html", "routes"); }

    @GetMapping("/cod/analyses/trafic")
    public ModelAndView codTrafficAnalysis() { return codPage("traffic-routes.html", "analysis"); }

    @GetMapping("/cod/cartes/edition")
    public ModelAndView codMapEditor() { return codPage("traffic_arrow-editor.html", null); }

    @GetMapping("/cod/assistant")
    public ModelAndView codAssistant() {
        return codPage("ai-assistant-v2.html", null);
    }

    @GetMapping("/cod/administration/base-de-donnees")
    public ModelAndView codDatabaseSettings() { return codPage("database-settings.html", null); }
    @GetMapping("/cod/administration/app-config")
    public ModelAndView codAppConfig() { return codPage("app-config.html", null); }

    @GetMapping("/cod/administration/catalogue-assistant")
    public ModelAndView codAssistantCatalog() { return codPage("ai-question-management.html", null); }

    private ModelAndView codPage(String page, String view) {
        String target = "/iframe/" + page;
        if (view != null) target += "?view=" + view;
        return new ModelAndView("forward:" + target);
    }

    @GetMapping(value = "/iframe/{name}", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<?> loadIframe(@PathVariable("name") String name, HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");
        String token = authorization != null && authorization.startsWith("Bearer ")
                ? authorization.substring(7)
                : findSessionToken(request);
        if (token == null || token.isBlank()) {
            return iframeAuthenticationRequired(request, name);
        }

        try {
            jwtSessionService.verifyAndCreateSession(token);
        } catch (Exception e) {
            return iframeAuthenticationRequired(request, name);
        }

        if (name.contains(".html"))
            name = name.replace(".html", "");

        ClassPathResource htmlFile = new ClassPathResource("static/app/iframe/" + name + ".html");

        if (!htmlFile.exists()) {
            return ResponseEntity.notFound().build();
        }

        try (var input = htmlFile.getInputStream()) {
            String html = StreamUtils.copyToString(input, StandardCharsets.UTF_8);
            if (!"ai-assistant-v2".equals(name)) {
                String sessionHandler = "<script defer src=\"/js/session-expired.js?v=20261022-session-expiry-1\"></script>";
                if (!html.contains("/js/session-expired.js")) {
                    int headEnd = html.toLowerCase().lastIndexOf("</head>");
                    if (headEnd >= 0) html = html.substring(0, headEnd) + sessionHandler + html.substring(headEnd);
                    else html = sessionHandler + html;
                }
            }
            return ResponseEntity.ok()
                    .contentType(MediaType.TEXT_HTML)
                    .body(html);
        } catch (java.io.IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    private String findSessionToken(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) return null;
        for (Cookie cookie : cookies) {
            if ("brg-rend-token".equals(cookie.getName())) return cookie.getValue();
        }
        return null;
    }

    private ResponseEntity<?> iframeAuthenticationRequired(HttpServletRequest request, String pageName) {
        String accept = request.getHeader("Accept");
        if (accept != null && accept.contains(MediaType.TEXT_HTML_VALUE)) {
            String next = URLEncoder.encode("/iframe/" + pageName, StandardCharsets.UTF_8);
            return ResponseEntity.status(302).location(URI.create("/login?next=" + next)).build();
        }
        return ResponseEntity.status(401).build();
    }



    @GetMapping("/coc9")
    public ModelAndView loadCocHome() {
        return new ModelAndView("forward:/quiz/index.html");
    }



    @GetMapping("/app-{name}")
    public ModelAndView loadHtmlByFileName(@PathVariable String name) {
        if (!name.contains(".html"))
            name = name + ".html";

        return new ModelAndView("forward:/app/" + name);
    }



    @GetMapping("/login")
    public ModelAndView loadLogin() {
        return new ModelAndView("forward:/app/login/login.html");
    }

    // Dynamic page resolver without auth
    // @GetMapping({"/{path}"})
    public ModelAndView loadPage(@PathVariable(required = false) String path, Model model) {
        if (path == null || path.isEmpty()) {
            return new ModelAndView("forward:/loader.html");

        }

        // 🔎 find page definition from your list
        final String finalPath = path.replace(".html", "");

        PageDto pageDef = PAGES.stream()
                .filter(p -> p.getPath().equalsIgnoreCase(finalPath))
                .findFirst()
                .orElse(null);

        if (pageDef == null) {
            // ❌ Unknown path → 404
            return new ModelAndView("forward:/error/404.html");
        }

        // ✅ always forward directly (no auth checks)
        return new ModelAndView("forward:" + pageDef.getUrl());
    }
    /*
     * // catch-all for frontend routes (optional, useful if you use SPA-like
     * navigation)
     * 
     * @GetMapping("/{path:^(?!api|static|assets).*$}")
     * public String fallback() {
     * return "forward:/loader.html";
     * }
     */

}
