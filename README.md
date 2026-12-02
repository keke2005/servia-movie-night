# Servia Movie Night

Servia Movie Night is a JavaFX movie streaming demo application that allows users to browse movies and watch YouTube trailers without login or registration.

## Features

- Three movie categories: Action, Comedy and Drama.
- Eight movies per category.
- Five visible movie cards on larger screens with horizontal scrolling.
- Rotating featured movie banner.
- Movie search and genre filters.
- Interactive hover effects.
- YouTube trailer playback.
- Play, pause, mute and fullscreen controls.
- Custom loading animation.
- Favourites and recently watched movies.
- Responsive layout and custom CSS.
- Custom controls without using the JavaFX Button class.

## Technologies Used

- Java 21
- JavaFX
- CSS
- JavaFX WebView
- IntelliJ IDEA
- Git and GitHub

## How to Run

1. Open the project in IntelliJ IDEA.
2. Configure Java 21 as the project SDK.
3. Download and configure the JavaFX 21 SDK.
4. Create an Application run configuration.
5. Set the main class to `com.example.movienight.Main`.
6. Configure the JavaFX module path and required modules in VM options.
7. Click the green Run button.

## Notes

- An internet connection is required to stream YouTube trailers.
- Favourites and recently watched movies are stored locally.
- No account or database is required.
- The Coming Soon section is a placeholder.

## Project Purpose

This application was developed as a group assignment for Interactive Multimedia at Limkokwing University of Creative Technology.

Internet is required for YouTube trailers and remote thumbnails. Embedded YouTube playback depends on WebView codec support and individual video embed permissions. `ERROR_MEDIA_INVALID` may be logged by JavaFX WebKit even when playback works. Some navigation sections are demonstrations, not online services. This application does not host full movies.

Please test the layout, player closing behaviour, favourites persistence and resizing on your computer.
