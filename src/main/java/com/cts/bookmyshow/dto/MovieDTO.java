package com.cts.bookmyshow.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class MovieDTO {
    private Long id;
    private String title;
    private String description;
    private String genre;
    private String language;
    private LocalDate releaseDate;
    private String posterUrl;
}