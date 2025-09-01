package org.example;

import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;
import java.util.Scanner;

public class MovieBookingApp {
    private static Scanner sc = new Scanner(System.in);
    private static User loggedInUser = null;

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n==== Movie Booking System ====");
            System.out.println("1. Signup");
            System.out.println("2. Login");
            System.out.println("3. Add Movie");
            System.out.println("4. View Movies");
            System.out.println("5. Book Movie");
            System.out.println("6. View My Bookings");
            System.out.println("7. Exit");
            System.out.print("Choose option: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1 -> signup();
                case 2 -> login();
                case 3 -> addMovie();
                case 4 -> viewMovies();
                case 5 -> bookMovie();
                case 6 -> viewBookings();
                case 7 -> System.exit(0);
                default -> System.out.println("Invalid choice!");
            }
        }
    }

    private static void signup() {
        System.out.print("Enter username: ");
        String uname = sc.nextLine();
        System.out.print("Enter password: ");
        String pass = sc.nextLine();

        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();
        session.save(new User(uname, pass));
        tx.commit();
        session.close();

        System.out.println("Signup successful!");
    }

    private static void login() {
        System.out.print("Enter username: ");
        String uname = sc.nextLine();
        System.out.print("Enter password: ");
        String pass = sc.nextLine();

        Session session = HibernateUtil.getSessionFactory().openSession();
        User user = (User) session.createQuery("FROM User WHERE username = :uname AND password = :pass")
                .setParameter("uname", uname)
                .setParameter("pass", pass)
                .uniqueResult();
        session.close();

        if (user != null) {
            loggedInUser = user;
            System.out.println("Login successful! Welcome " + uname);
        } else {
            System.out.println("Invalid credentials!");
        }
    }

    private static void addMovie() {
        if (loggedInUser == null) {
            System.out.println("Please login first!");
            return;
        }

        System.out.print("Enter movie title: ");
        String title = sc.nextLine();
        System.out.print("Enter genre: ");
        String genre = sc.nextLine();
        System.out.print("Enter available seats: ");
        int seats = sc.nextInt(); sc.nextLine();

        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();
        session.save(new Movie(title, genre, seats));
        tx.commit();
        session.close();

        System.out.println("Movie added!");
    }

    private static void viewMovies() {
        Session session = HibernateUtil.getSessionFactory().openSession();
        List<Movie> movies = session.createQuery("FROM Movie", Movie.class).list();
        session.close();

        if (movies.isEmpty()) {
            System.out.println("No movies available!");
        } else {
            for (Movie m : movies) {
                System.out.println(m.getId() + ". " + m.getTitle() + " | " + m.getGenre() +
                        " | Seats: " + m.getAvailableSeats());
            }
        }
    }

    private static void bookMovie() {
        if (loggedInUser == null) {
            System.out.println("Please login first!");
            return;
        }

        viewMovies();
        System.out.print("Enter movie id to book: ");
        int movieId = sc.nextInt();
        System.out.print("Enter number of seats: ");
        int seats = sc.nextInt(); sc.nextLine();

        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();

        Movie movie = session.get(Movie.class, movieId);
        if (movie != null && movie.getAvailableSeats() >= seats) {
            movie.setAvailableSeats(movie.getAvailableSeats() - seats);
            Booking booking = new Booking(loggedInUser, movie, seats);
            session.save(booking);
            session.update(movie);
            tx.commit();
            System.out.println("Booking successful!");
        } else {
            System.out.println("Not enough seats!");
            tx.rollback();
        }

        session.close();
    }

    private static void viewBookings() {
        if (loggedInUser == null) {
            System.out.println("Please login first!");
            return;
        }

        Session session = HibernateUtil.getSessionFactory().openSession();
        List<Booking> bookings = session.createQuery("FROM Booking WHERE user.id = :uid", Booking.class)
                .setParameter("uid", loggedInUser.getId())
                .list();
        session.close();

        if (bookings.isEmpty()) {
            System.out.println("No bookings yet!");
        } else {
            for (Booking b : bookings) {
                System.out.println("Booking ID: " + b.getId() + " | Movie: " + b.getMovie().getTitle() +
                        " | Seats: " + b.getSeatsBooked());
            }
        }
    }
}

