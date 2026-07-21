package com.cinemabooking.controller;

import com.cinemabooking.model.AppUser;
import com.cinemabooking.service.FavoriteMovieService;
import com.cinemabooking.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.net.URI;
import java.util.Map;

@Controller
public class FavoriteMovieController {

    private final FavoriteMovieService favoriteMovieService;
    private final UserService userService;

    public FavoriteMovieController(FavoriteMovieService favoriteMovieService, UserService userService) {
        this.favoriteMovieService = favoriteMovieService;
        this.userService = userService;
    }

    @GetMapping("/favorites")
    public String favorites(Authentication authentication, Model model) {
        AppUser user = userService.getCurrentUser(authentication);
        model.addAttribute("movies", favoriteMovieService.findFavoriteMovies(user));
        model.addAttribute("favoriteMovieIds", favoriteMovieService.findFavoriteMovieIds(user));
        return "user/favorites";
    }

    @PostMapping("/favorites/movies/{id}/toggle")
    public String toggleFavorite(
        @PathVariable Long id,
        Authentication authentication,
        HttpServletRequest request,
        RedirectAttributes redirectAttributes
    ) {
        AppUser user = userService.getCurrentUser(authentication);
        boolean added = favoriteMovieService.toggle(user, id);
        redirectAttributes.addFlashAttribute(
            "successMessage",
            added ? "Đã thêm phim vào danh sách yêu thích" : "Đã bỏ phim khỏi danh sách yêu thích"
        );
        return "redirect:" + safeReturnPath(request.getHeader("Referer"));
    }

    @PostMapping("/favorites/movies/{id}/toggle.json")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> toggleFavoriteJson(@PathVariable Long id, Authentication authentication) {
        AppUser user = userService.getCurrentUser(authentication);
        boolean added = favoriteMovieService.toggle(user, id);
        return ResponseEntity.ok(Map.of(
            "favorite", added,
            "label", added ? "♥" : "♡",
            "title", added ? "Bỏ yêu thích" : "Thêm vào yêu thích",
            "detailLabel", added ? "♥ Đã yêu thích" : "♡ Thêm yêu thích"
        ));
    }

    private String safeReturnPath(String referer) {
        if (referer == null || referer.isBlank()) {
            return "/favorites";
        }
        try {
            URI uri = URI.create(referer);
            String path = uri.getPath();
            if (path != null && path.startsWith("/")) {
                String query = uri.getQuery();
                return query == null ? path : path + "?" + query;
            }
        } catch (IllegalArgumentException ignored) {
            if (referer.startsWith("/") && !referer.startsWith("//") && !referer.contains("\\")) {
                return referer;
            }
        }
        return "/favorites";
    }
}
