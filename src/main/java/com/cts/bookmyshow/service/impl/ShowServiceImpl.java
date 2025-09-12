package com.cts.bookmyshow.service.impl;

import com.cts.bookmyshow.model.Show;
import com.cts.bookmyshow.repository.ShowRepository;
import com.cts.bookmyshow.service.ShowService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ShowServiceImpl implements ShowService {

    private final ShowRepository showRepository;

    @Override
    public Show createShow(Show show) {
        boolean exists = showRepository.existsByScreenIdAndShowTime(
            show.getScreen().getId(), show.getShowTime()
        );
        if (exists) {
            throw new IllegalArgumentException("❌ A show is already scheduled on this screen at that time.");
        }
        return showRepository.save(show);
    }

    @Override
    public List<Show> listAll() {
        return showRepository.findAll();
    }
}
