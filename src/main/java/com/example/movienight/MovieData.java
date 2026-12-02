package com.example.movienight;

import java.util.List;

public final class MovieData {
    private MovieData() {}
    public static final List<String> CATEGORIES = List.of("Action", "Comedy", "Drama");

    public static List<Movie> getMovies(String category) {
        return switch (category) {
            case "Action" -> List.of(
                new Movie("Avengers: Endgame", "TcMBFSGVi1c", "Action"),
                new Movie("John Wick: Chapter 4", "qEVUtrk8_B4", "Action"),
                new Movie("Top Gun: Maverick", "giXco2jaZ_4", "Action"),
                new Movie("The Batman", "mqqft2x_Aa4", "Action"),
                new Movie("Fast X", "32RAq6JzY-w", "Action"),
                new Movie("Black Panther", "xjDjIWPwcPU", "Action"),
                new Movie("Extraction 2", "Y274jZs5s7s", "Action"),
                new Movie("Mission: Impossible – Fallout", "wb49-oV0F78", "Action")
            );
            case "Comedy" -> List.of(
                new Movie("Free Guy", "X2m-08cOAbc", "Comedy"),
                new Movie("Jumanji: Welcome to the Jungle", "2QKg5SZ_35I", "Comedy"),
                new Movie("Home Alone", "eeWPB4srvEg", "Comedy"),
                new Movie("Barbie", "pBk4NYhWNMM", "Comedy"),
                new Movie("Deadpool 2", "D86RtevtfrA", "Comedy"),
                new Movie("The Mask", "LZlW3I3a9p0", "Comedy"),
                new Movie("Mean Girls", "oDU84m5Q5aA", "Comedy"),
                new Movie("Ghostbusters: Afterlife", "ahZFCF--uRY", "Comedy")
            );
            case "Drama" -> List.of(
                new Movie("Titanic", "kVrqfYjkTdQ", "Drama"),
                new Movie("Joker", "zAGVQLHvwOY", "Drama"),
                new Movie("Interstellar", "zSWdZVtXT7E", "Drama"),
                new Movie("Oppenheimer", "uYPbbksJxIg", "Drama"),
                new Movie("The Pursuit of Happyness", "7guyl6_7sBo", "Drama"),
                new Movie("Forrest Gump", "bLvqoHBptjg", "Drama"),
                new Movie("A Star Is Born", "nSbzyEJ8X9E", "Drama"),
                new Movie("La La Land", "0pdqf4P9MB8", "Drama")
            );
            default -> List.of();
        };
    }
}
