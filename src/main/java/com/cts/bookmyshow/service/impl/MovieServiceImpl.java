package com.cts.bookmyshow.service.impl;

import com.cts.bookmyshow.model.Movie;
import com.cts.bookmyshow.repository.MovieRepository;
import com.cts.bookmyshow.service.MovieService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MovieServiceImpl implements MovieService {

    private final MovieRepository repo;

    @Override
    public Movie save(Movie movie) {
        return repo.save(movie);
    }

    @Override
    public List<Movie> listAll() {
        return repo.findAll();
    }

    @Override
    public List<Movie> search(String q) {
        return repo.findByTitleContainingIgnoreCase(q);
    }

    @Override
    public List<Movie> byGenre(String genre) {
        return repo.findByGenreIgnoreCase(genre);
    }

    @Override
    public List<Movie> byLanguage(String lang) {
        return repo.findByLanguageIgnoreCase(lang);
    }

    @Override
    public List<Movie> byReleaseDate(LocalDate date) {
        return repo.findByReleaseDate(date); // ✅ Added
    }

    @Override
    public Movie get(Long id) {
        return repo.findById(id).orElseThrow();
    }

    @Override
    public void deleteMovieById(Long id) {
        repo.deleteById(id);
    }
}
