package com.cts.bookmyshow.service;

import com.cts.bookmyshow.model.Movie;

import java.time.LocalDate;
import java.util.List;

public interface MovieService {
    Movie save(Movie movie);
    List<Movie> listAll();
    List<Movie> search(String q);
    List<Movie> byGenre(String genre);
    List<Movie> byLanguage(String lang);
    List<Movie> byReleaseDate(LocalDate date); 
    Movie get(Long id);
    void deleteMovieById(Long id);
}
