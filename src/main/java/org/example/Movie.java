package org.example;

import lombok.Data;

import javax.persistence.*;

@Entity
@Table(name = "movies")
@Data
public class Movie {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String title;
    private String genre;
    private int availableSeats;

    public Movie() {}
    public Movie(String title, String genre, int availableSeats) {
        this.title = title;
        this.genre = genre;
        this.availableSeats = availableSeats;
    }
}
