# Servia Movie Night — No Login Edition

JavaFX 21 + Maven, built from the uploaded Servia Movie Night project. The application opens directly to the movie dashboard, without login or registration.

## Run

Java 21 and Maven required. Open the `movie-night-maven` directory and run:

```bash
mvn clean javafx:run
```

## Features

- Home with rotating featured banner, 3 genres and 8 movie trailers per genre
- Five visible cards on larger desktop widths; fewer cards on smaller windows, with arrow scrolling
- Search, genre filters, hover animations and movie details
- YouTube trailer player inside JavaFX WebView, custom controls and loading animation
- Favourites and Recently Watched saved locally to `~/.servia-movie-night/guest.properties`
- Trending, Coming Soon (placeholder), Settings, My Library and Support sections
- Compact navigation menu on narrow windows; dark scrollbars
- No JavaFX `Button` class used

## Notes

Internet is required for YouTube trailers and remote thumbnails. Embedded YouTube playback depends on WebView codec support and individual video embed permissions. `ERROR_MEDIA_INVALID` may be logged by JavaFX WebKit even when playback works. Some navigation sections are demonstrations, not online services. This application does not host full movies.

Please test the layout, player closing behaviour, favourites persistence and resizing on your computer.
