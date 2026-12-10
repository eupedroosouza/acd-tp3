package io.github.eupedroosouza.musik.data;

import com.mpatric.mp3agic.Mp3File;

import java.nio.file.Path;

public record LoadedMusic(Path path, String artist, String title, Mp3File mp3) {

}
