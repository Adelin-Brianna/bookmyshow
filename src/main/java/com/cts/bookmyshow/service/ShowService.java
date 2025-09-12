package com.cts.bookmyshow.service;

import com.cts.bookmyshow.model.Show;

import java.util.List;

public interface ShowService {
    Show createShow(Show show);
    List<Show> listAll();
}
