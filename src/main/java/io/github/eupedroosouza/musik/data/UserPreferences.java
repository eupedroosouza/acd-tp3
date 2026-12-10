package io.github.eupedroosouza.musik.data;

import io.github.eupedroosouza.musik.service.UserService;

import java.nio.file.Path;

public class UserPreferences {

    private Path musicPath;

    public Path getMusicPath() {
        return musicPath;
    }

    public void setMusicPath(Path musicPath) {
        this.musicPath = musicPath;
    }


    public static UserPreferences getPreferences() {
        return UserService.INSTANCE.getPreferences();
    }
}
