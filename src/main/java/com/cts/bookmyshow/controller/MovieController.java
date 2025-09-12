package com.cts.bookmyshow.controller;

import com.cts.bookmyshow.model.Movie;
import com.cts.bookmyshow.model.Show;
import com.cts.bookmyshow.repository.ShowRepository;
import com.cts.bookmyshow.service.MovieService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/movies")
public class MovieController {

    private final MovieService movieService;
    private final ShowRepository showRepository;

    // View Movie Details
    @GetMapping("/{id}")
    public String viewMovie(@PathVariable Long id, Model model) {
        Movie m = movieService.get(id);
        List<Show> shows = showRepository.findByMovieId(id);
        model.addAttribute("movie", m);
        model.addAttribute("shows", shows);
        return "view_movie";
    }

    // Search Movies
    @GetMapping("/search")
    public String search(@RequestParam String q, Model model) {
        model.addAttribute("movies", movieService.search(q));
        return "index";
    }

    // Filter by Genre
    @GetMapping("/genre/{genre}")
    public String byGenre(@PathVariable String genre, Model model) {
        model.addAttribute("movies", movieService.byGenre(genre));
        return "index";
    }

    // Filter by Language
    @GetMapping("/lang/{lang}")
    public String byLang(@PathVariable String lang, Model model) {
        model.addAttribute("movies", movieService.byLanguage(lang));
        return "index";
    }

    // Filter by Release Date
    @GetMapping("/date/{date}")
    public String byReleaseDate(@PathVariable String date, Model model) {
        LocalDate releaseDate = LocalDate.parse(date);
        model.addAttribute("movies", movieService.byReleaseDate(releaseDate));
        return "index";
    }

    // List All Movies
    @GetMapping
    public String listAllMovies(Model model) {
        List<Movie> movies = movieService.listAll();
        model.addAttribute("movies", movies);
        return "movies";
    }

    // Delete Movie
    @GetMapping("/delete/{id}")
    public String deleteMovie(@PathVariable Long id) {
        movieService.deleteMovieById(id);
        return "redirect:/movies";
    }

    @GetMapping("/admin/movies/edit/{id}")
    public String editMovie(@PathVariable Long id, Model model) {
        Movie movie = movieService.get(id);
        model.addAttribute("movie", movie);
        return "admin/edit_movie"; // ✅ This must match your template path
    }


    // Handle Update Submission
    @PostMapping("/admin/movies/update")
    public String updateMovie(@ModelAttribute Movie movie) {
        movieService.save(movie);
        return "redirect:/movies";
    }

}
