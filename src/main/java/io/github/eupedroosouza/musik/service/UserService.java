package io.github.eupedroosouza.musik.service;

import io.github.eupedroosouza.musik.MusikApplication;
import io.github.eupedroosouza.musik.data.UserPreferences;
import io.github.eupedroosouza.musik.util.AlertUtil;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;

public class UserService {

    public static final String MUSIC_PATH_KEY = "music_path";
    public static final UserService INSTANCE = new UserService();

    private UserPreferences preferences;

    public void loadPreferences() {
        Preferences prefs = Preferences.userNodeForPackage(MusikApplication.class);

        String musicPathPref = prefs.get(MUSIC_PATH_KEY, null);
//        String musicPathPref = null; // to do tests uncomment
        Path musicPath = null;
        if (musicPathPref != null) {
            musicPath = Paths.get(musicPathPref);
        }

        preferences = new UserPreferences();
        preferences.setMusicPath(musicPath);

        if (preferences.getMusicPath() != null &&
                (!Files.exists(preferences.getMusicPath()) ||
                        !Files.isDirectory(preferences.getMusicPath()))) {
            preferences.setMusicPath(null);
            try {
                savePreferences();
            } catch (BackingStoreException ex) {
                AlertUtil.fatal(ex);
            }
        }

    }

    public void savePreferences() throws BackingStoreException {
        if (preferences == null) {
            return;
        }

        Preferences prefs = Preferences.userNodeForPackage(MusikApplication.class);
        if (preferences.getMusicPath() == null) {
            prefs.remove(MUSIC_PATH_KEY);
        } else {
            prefs.put(MUSIC_PATH_KEY, Optional.ofNullable(preferences.getMusicPath()).map(Path::toString).orElse(null));

        }

        prefs.flush();
    }

    public UserPreferences getPreferences() {
        return preferences;
    }
}
