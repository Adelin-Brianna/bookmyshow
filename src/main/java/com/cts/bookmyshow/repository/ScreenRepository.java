package com.cts.bookmyshow.repository;

import com.cts.bookmyshow.model.Screen;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ScreenRepository extends JpaRepository<Screen,Long> {
    List<Screen> findByTheatreId(Long theatreId);
}
