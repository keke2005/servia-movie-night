package com.example.movienight;

public class Movie {
    private final String title;
    private final String youtubeId;
    private final String category;

    public Movie(String title, String youtubeId, String category) {
        this.title = title;
        this.youtubeId = youtubeId;
        this.category = category;
    }

    public String getTitle() {
        return title;
    }
    public String getYoutubeId() {
        return youtubeId;
    }
    public String getCategory() {
        return category;
    }
    public String getThumbnailUrl() {
        return "https://i.ytimg.com/vi/" + youtubeId + "/hqdefault.jpg";
    }
}
