package com.cts.bookmyshow.controller;

import com.cts.bookmyshow.model.*;
import com.cts.bookmyshow.repository.*;
import com.cts.bookmyshow.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final MovieRepository movieRepo;
    private final TheatreRepository theatreRepo;
    private final ScreenRepository screenRepo;
    private final ShowRepository showRepo;
    private final UserService userService;

    // Dashboard
    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("moviesCount", movieRepo.count());
        model.addAttribute("theatresCount", theatreRepo.count());
        model.addAttribute("showsCount", showRepo.count());
        return "admin/index";
    }

    // Movies
    @GetMapping("/movies")
    public String movies(Model model) {
        model.addAttribute("movies", movieRepo.findAll());
        return "admin/movies";
    }

    @GetMapping("/movies/add")
    public String addMovieForm(Model model) {
        model.addAttribute("movie", new Movie());
        return "admin/add_movie";
    }

    @PostMapping("/movies/add")
    public String saveMovie(@ModelAttribute Movie movie) {
        movieRepo.save(movie);
        return "redirect:/admin/movies";
    }

    @GetMapping("/movies/edit/{id}")
    public String editMovie(@PathVariable Long id, Model model) {
        Movie movie = movieRepo.findById(id).orElse(null);
        if (movie == null) return "redirect:/admin/movies";
        model.addAttribute("movie", movie);
        return "admin/edit_movie";
    }

    @PostMapping("/movies/update")
    public String updateMovie(@ModelAttribute Movie movie) {
        movieRepo.save(movie);
        return "redirect:/admin/movies";
    }

    // Theatres
    @GetMapping("/theatres")
    public String theatres(Model model) {
        model.addAttribute("theatres", theatreRepo.findAll());
        return "admin/theatres";
    }

    @GetMapping("/theatres/add")
    public String addTheatreForm(Model model) {
        model.addAttribute("theatre", new Theatre());
        return "admin/add_theatre";
    }

    @PostMapping("/theatres/add")
    public String saveTheatre(@ModelAttribute Theatre theatre) {
        theatreRepo.save(theatre);
        return "redirect:/admin/theatres";
    }

    // Screens
    @GetMapping("/screens/add")
    public String addScreenForm(Model model) {
        model.addAttribute("screen", new Screen());
        model.addAttribute("theatres", theatreRepo.findAll());
        return "admin/add_screen";
    }

    @PostMapping("/screens/add")
    public String saveScreen(@ModelAttribute Screen screen) {
        screenRepo.save(screen);
        return "redirect:/admin/theatres";
    }

    @GetMapping("/screens/by-theatre/{theatreId}")
    @ResponseBody
    public List<Screen> getScreensByTheatre(@PathVariable Long theatreId) {
        return screenRepo.findByTheatreId(theatreId);
    }

    // Shows
    @GetMapping("/shows")
    public String shows(Model model) {
        model.addAttribute("shows", showRepo.findAll());
        model.addAttribute("movies", movieRepo.findAll());
        model.addAttribute("theatres", theatreRepo.findAll());
        model.addAttribute("screens", screenRepo.findAll());
        return "admin/schedule_show";
    }

    @PostMapping("/shows/add")
    public String addShow(@RequestParam Long movieId,
                          @RequestParam Long theatreId,
                          @RequestParam Long screenId,
                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime showTime,
                          @RequestParam double pricePerSeat,
                          Model model) {

        if (showRepo.existsByScreenIdAndShowTime(screenId, showTime)) {
            model.addAttribute("error", "❌ A show is already scheduled on this screen at that time.");
            return shows(model);
        }

        Show show = Show.builder()
                .movie(movieRepo.findById(movieId).orElse(null))
                .theatre(theatreRepo.findById(theatreId).orElse(null))
                .screen(screenRepo.findById(screenId).orElse(null))
                .showTime(showTime)
                .pricePerSeat(pricePerSeat)
                .build();

        showRepo.save(show);
        return "redirect:/admin/shows";
    }

    @PostMapping("/shows/update")
    public String updateShow(@RequestParam Long showId,
                             @RequestParam Long movieId,
                             @RequestParam Long theatreId,
                             @RequestParam Long screenId,
                             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime showTime,
                             @RequestParam double pricePerSeat,
                             Model model) {

        boolean conflict = showRepo.findAll().stream()
            .anyMatch(s -> !s.getId().equals(showId) &&
                           s.getScreen().getId().equals(screenId) &&
                           s.getShowTime().equals(showTime));

        if (conflict) {
            Show show = Show.builder()
                    .id(showId)
                    .movie(movieRepo.findById(movieId).orElse(null))
                    .theatre(theatreRepo.findById(theatreId).orElse(null))
                    .screen(screenRepo.findById(screenId).orElse(null))
                    .showTime(showTime)
                    .pricePerSeat(pricePerSeat)
                    .build();

            model.addAttribute("error", "❌ Another show is already scheduled on this screen at that time.");
            model.addAttribute("show", show);
            model.addAttribute("movies", movieRepo.findAll());
            model.addAttribute("theatres", theatreRepo.findAll());
            model.addAttribute("screens", screenRepo.findAll());
            return "admin/edit_show";
        }

        Show show = showRepo.findById(showId).orElse(null);
        if (show == null) return "redirect:/admin/shows";

        show.setMovie(movieRepo.findById(movieId).orElse(null));
        show.setTheatre(theatreRepo.findById(theatreId).orElse(null));
        show.setScreen(screenRepo.findById(screenId).orElse(null));
        show.setShowTime(showTime);
        show.setPricePerSeat(pricePerSeat);

        showRepo.save(show);
        return "redirect:/admin/shows";
    }

    @GetMapping("/shows/delete/{id}")
    public String deleteShow(@PathVariable Long id) {
        if (showRepo.existsById(id)) {
            showRepo.deleteById(id);
        }
        return "redirect:/admin/shows";
    }

    // Profile
    @GetMapping("/profile")
    public String adminProfile(@AuthenticationPrincipal UserDetails principal, Model model) {
        User user = userService.findByEmail(principal.getUsername());
        model.addAttribute("user", user);
        return "admin/profile";
    }
}
