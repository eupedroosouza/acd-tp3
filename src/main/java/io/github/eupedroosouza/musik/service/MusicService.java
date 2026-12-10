package io.github.eupedroosouza.musik.service;

import com.mpatric.mp3agic.InvalidDataException;
import com.mpatric.mp3agic.Mp3File;
import com.mpatric.mp3agic.UnsupportedTagException;
import io.github.eupedroosouza.musik.data.LoadedMusic;
import io.github.eupedroosouza.musik.util.AlertUtil;
import io.github.eupedroosouza.musik.util.TernarySearchTrie;
import io.github.eupedroosouza.musik.util.Util;

import java.io.IOException;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class MusicService {

    public static final MusicService INSTANCE = new MusicService();

    private final HashMap<Path, LoadedMusic> loadedMusics = new HashMap<>();
    private TernarySearchTrie<Path> artistTrie;
    private TernarySearchTrie<Path> titleTrie;

    public void loadMusics(Path musicDirectory) {
        this.loadedMusics.clear();

        List<Path> files;

        try {
            files = Util.recursiveFileList(musicDirectory)
                    .stream()
                    .filter(path -> {
                        String ext = Util.getFileExtension(path);
                        return ext != null && ext.equalsIgnoreCase("mp3");
                    })
                    .toList();
        } catch (IOException ex) {
            AlertUtil.fatal(ex);
            return;
        }


        for (Path path : files) {
            Mp3File mp3File;
            try {
                mp3File = new Mp3File(path);
            } catch (Exception ex) {
                System.err.println("Erro ao tentar carregar a musica em: \"" + path + "\"");
                ex.printStackTrace(System.err);
                continue;
            }

            String artist;
            String title;

            if (mp3File.hasId3v1Tag()) {
                artist = mp3File.getId3v1Tag().getArtist();
                title = mp3File.getId3v1Tag().getTitle();
            } else if (mp3File.hasId3v2Tag()) {
                artist = mp3File.getId3v2Tag().getArtist();
                title = mp3File.getId3v2Tag().getTitle();
            } else {
                continue;
            }

            if (artist == null || title == null) {
                continue;
            }

            this.loadedMusics.put(path, new LoadedMusic(path, artist, title, mp3File));
        }

        System.out.println("Foram carregadas " + loadedMusics.size() + " musicas.");

        artistTrie = new TernarySearchTrie<>();
        titleTrie = new TernarySearchTrie<>();

        for (LoadedMusic loadedMusic : loadedMusics.values()) {
            artistTrie.put(loadedMusic.artist().toLowerCase(), loadedMusic.path());
            titleTrie.put(loadedMusic.title().toLowerCase(), loadedMusic.path());
        }
    }

    public Collection<LoadedMusic> findMusic(String query) {
        Stream<LoadedMusic> stream;
        if (query == null || query.isEmpty()) {
            stream = loadedMusics.values().stream();
        } else {
            query = query.toLowerCase();
            stream = Stream.concat(findOnTrie(artistTrie, query).stream(), findOnTrie(titleTrie, query).stream());
        }
        return stream
                .sorted(Comparator.comparing(o -> o.artist().toLowerCase()))
                .toList();
    }

    private List<LoadedMusic> findOnTrie(TernarySearchTrie<Path> trie, String query) {
        List<LoadedMusic> list = new ArrayList<>();
        for (String key : trie.keysWithPrefix(query)) {
            Path path = trie.get(key);
            if (path == null) {
                continue;
            }
            LoadedMusic loadedMusic = loadedMusics.get(path);
            if (loadedMusic != null) {
                list.add(loadedMusic);
            }
        }
        return list;
    }

}
