package com.example.movienight;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public final class GuestStore {

    private static final Path FILE = Paths.get(
            System.getProperty("user.home"),
            ".servia-movie-night",
            "guest.properties"
    );

    private final Properties data = new Properties();

    public GuestStore() {
        try {
            if (Files.exists(FILE)) {
                try (InputStream in = Files.newInputStream(FILE)) {
                    data.load(in);
                }
            }
        } catch (IOException ex) {
            System.err.println("Cannot load library: " + ex.getMessage());
        }
    }

    public boolean isFavorite(Movie movie) {
        return items("favorites").contains(movie.getYoutubeId());
    }

    public void toggleFavorite(Movie movie) {
        LinkedHashSet<String> list =
                new LinkedHashSet<>(items("favorites"));

        if (!list.remove(movie.getYoutubeId())) {
            list.add(movie.getYoutubeId());
        }

        putItems("favorites", list);
    }

    public void watched(Movie movie) {
        LinkedHashSet<String> list = new LinkedHashSet<>();

        list.add(movie.getYoutubeId());
        list.addAll(items("history"));

        while (list.size() > 40) {
            String last = null;

            for (String id : list) {
                last = id;
            }

            list.remove(last);
        }

        putItems("history", list);
    }

    public Set<String> items(String key) {
        String raw = data.getProperty(key, "");

        return raw.isBlank()
                ? Set.of()
                : new LinkedHashSet<>(Arrays.asList(raw.split(",")));
    }

    public boolean sound() {
        return Boolean.parseBoolean(data.getProperty("sound", "true"));
    }

    public void sound(boolean enabled) {
        data.setProperty("sound", Boolean.toString(enabled));
        save();
    }

    private void putItems(String key, Collection<String> values) {
        data.setProperty(key, String.join(",", values));
        save();
    }

    private void save() {
        try {
            Files.createDirectories(FILE.getParent());

            try (OutputStream out = Files.newOutputStream(FILE)) {
                data.store(out, "Servia guest library");
            }
        } catch (IOException ex) {
            System.err.println("Cannot save library: " + ex.getMessage());
        }
    }
}