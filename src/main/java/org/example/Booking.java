package org.example;

import lombok.Data;

import javax.persistence.*;

@Entity
@Table(name = "bookings")
@Data
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @ManyToOne
    private User user;

    @ManyToOne
    private Movie movie;

    private int seatsBooked;

    public Booking() {}
    public Booking(User user, Movie movie, int seatsBooked) {
        this.user = user;
        this.movie = movie;
        this.seatsBooked = seatsBooked;
    }

    // Getters and setters
}

