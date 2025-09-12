package com.cts.bookmyshow.repository;

import com.cts.bookmyshow.model.Show;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ShowRepository extends JpaRepository<Show, Long> {
    List<Show> findByMovieId(Long movieId);
    List<Show> findByTheatreId(Long theatreId);
    List<Show> findByShowTimeBetween(LocalDateTime start, LocalDateTime end);

    boolean existsByScreenIdAndShowTime(Long screenId, LocalDateTime showTime);
}
