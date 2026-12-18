import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.List;
import java.util.NoSuchElementException;

record Track(String name, String artist, String genre, int totalTime) {
    Track {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name cannot be null or empty");
        }
        if (artist == null || artist.isBlank()) {
            throw new IllegalArgumentException("artist cannot be null or empty");
        }
        if (genre == null || genre.isBlank()) {
            throw new IllegalArgumentException("genre cannot be null or empty");
        }
        if (totalTime <= 0) {
            throw new IllegalArgumentException("totalTime must be positive");
        }
    }
}

interface MusicIterator<T> {
    boolean hasNext();
    T next();
    void remove();
}

class Playlist {
    private final List<Track> tracks = new ArrayList<>();
    private int modCount = 0;

    public void addTrack(Track track) {
        if (track == null) {
            throw new IllegalArgumentException("track cannot be null");
        }
        tracks.add(track);
        modCount++;
    }

    public boolean removeTrack(Track track) {
        if (track == null) {
            throw new IllegalArgumentException("track cannot be null");
        }
        boolean removed = tracks.remove(track);
        if (removed) {
            modCount++;
        }
        return removed;
    }

    public int size() {
        return tracks.size();
    }

    Track getTrackAt(int index) {
        return tracks.get(index);
    }

    void removeAt(int index) {
        tracks.remove(index);
        modCount++;
    }

    int getModCount() {
        return modCount;
    }

    public MusicIterator<Track> sequentialIterator() {
        return new SequentialIterator(this);
    }

    public MusicIterator<Track> reverseIterator() {
        return new ReverseIterator(this);
    }

    public MusicIterator<Track> genreIterator(String genre) {
        if (genre == null || genre.isBlank()) {
            throw new IllegalArgumentException("genre filter cannot be null or blank");
        }
        return new GenreIterator(this, genre);
    }
}

class SequentialIterator implements MusicIterator<Track> {
    private final Playlist playlist;
    private int index = 0;
    private int lastReturned = -1;
    private int expectedModCount;

    SequentialIterator(Playlist playlist) {
        if (playlist == null) {
            throw new IllegalArgumentException("playlist cannot be null");
        }
        this.playlist = playlist;
        this.expectedModCount = playlist.getModCount();
    }

    private void checkForComodification() {
        if (playlist.getModCount() != expectedModCount) {
            throw new ConcurrentModificationException("Playlist modified externally during iteration");
        }
    }

    @Override
    public boolean hasNext() {
        checkForComodification();
        return index < playlist.size();
    }

    @Override
    public Track next() {
        if (!hasNext()) {
            throw new NoSuchElementException("No more tracks in sequential iterator");
        }
        lastReturned = index;
        return playlist.getTrackAt(index++);
    }

    @Override
    public void remove() {
        checkForComodification();
        if (lastReturned == -1) {
            throw new IllegalStateException("next() must be called before remove()");
        }
        playlist.removeAt(lastReturned);
        index = lastReturned;
        lastReturned = -1;
        expectedModCount = playlist.getModCount();
    }
}

class ReverseIterator implements MusicIterator<Track> {
    private final Playlist playlist;
    private int index;
    private int lastReturned = -1;
    private int expectedModCount;

    ReverseIterator(Playlist playlist) {
        if (playlist == null) {
            throw new IllegalArgumentException("playlist cannot be null");
        }
        this.playlist = playlist;
        this.index = playlist.size() - 1;
        this.expectedModCount = playlist.getModCount();
    }

    private void checkForComodification() {
        if (playlist.getModCount() != expectedModCount) {
            throw new ConcurrentModificationException("Playlist modified externally during iteration");
        }
    }

    @Override
    public boolean hasNext() {
        checkForComodification();
        return index >= 0;
    }

    @Override
    public Track next() {
        if (!hasNext()) {
            throw new NoSuchElementException("No more tracks in reverse iterator");
        }
        lastReturned = index;
        return playlist.getTrackAt(index--);
    }

    @Override
    public void remove() {
        checkForComodification();
        if (lastReturned == -1) {
            throw new IllegalStateException("next() must be called before remove()");
        }
        playlist.removeAt(lastReturned);
        lastReturned = -1;
        expectedModCount = playlist.getModCount();
    }
}

class GenreIterator implements MusicIterator<Track> {
    private final Playlist playlist;
    private final String targetGenre;
    private int index = 0;
    private int lastReturned = -1;
    private int expectedModCount;

    GenreIterator(Playlist playlist, String targetGenre) {
        if (playlist == null) {
            throw new IllegalArgumentException("playlist cannot be null");
        }
        if (targetGenre == null || targetGenre.isBlank()) {
            throw new IllegalArgumentException("targetGenre cannot be null or blank");
        }
        this.playlist = playlist;
        this.targetGenre = targetGenre;
        this.expectedModCount = playlist.getModCount();
        advanceToMatch();
    }

    private void checkForComodification() {
        if (playlist.getModCount() != expectedModCount) {
            throw new ConcurrentModificationException("Playlist modified externally during iteration");
        }
    }

    private void advanceToMatch() {
        while (index < playlist.size()) {
            if (playlist.getTrackAt(index).genre().equalsIgnoreCase(targetGenre)) {
                return;
            }
            index++;
        }
    }

    @Override
    public boolean hasNext() {
        checkForComodification();
        return index < playlist.size();
    }

    @Override
    public Track next() {
        if (!hasNext()) {
            throw new NoSuchElementException("No more matching tracks for genre: " + targetGenre);
        }
        lastReturned = index;
        Track match = playlist.getTrackAt(index++);
        advanceToMatch();
        return match;
    }

    @Override
    public void remove() {
        checkForComodification();
        if (lastReturned == -1) {
            throw new IllegalStateException("next() must be called before remove()");
        }
        playlist.removeAt(lastReturned);
        index = lastReturned;
        lastReturned = -1;
        expectedModCount = playlist.getModCount();
        advanceToMatch();
    }
}

public class IteratorDemo {
    private static <T extends Throwable> void assertThrows(Class<T> type, Runnable action, String label) {
        boolean threw = false;
        try {
            action.run();
        } catch (Throwable ex) {
            if (type.isInstance(ex)) {
                threw = true;
            } else {
                throw new AssertionError("Wrong exception for " + label + ": " + ex);
            }
        }
        assert threw : "Expected " + type.getSimpleName() + " for: " + label;
    }

    public static void main(String[] args) {
        Track t1 = new Track("Bohemian Rhapsody", "Queen", "Rock", 354);
        Track t2 = new Track("Blinding Lights", "The Weeknd", "Pop", 200);
        Track t3 = new Track("Hotel California", "Eagles", "Rock", 390);
        Track t4 = new Track("Levitating", "Dua Lipa", "Pop", 203);

        Playlist playlist = new Playlist();
        playlist.addTrack(t1);
        playlist.addTrack(t2);
        playlist.addTrack(t3);
        playlist.addTrack(t4);

        // 1. Sequential traversal
        List<String> seqNames = new ArrayList<>();
        MusicIterator<Track> seqIt = playlist.sequentialIterator();
        while (seqIt.hasNext()) {
            seqNames.add(seqIt.next().name());
        }
        assert List.of("Bohemian Rhapsody", "Blinding Lights", "Hotel California", "Levitating").equals(seqNames);
        assertThrows(NoSuchElementException.class, seqIt::next, "sequential exhausted");

        // 2. Reverse traversal
        List<String> revNames = new ArrayList<>();
        MusicIterator<Track> revIt = playlist.reverseIterator();
        while (revIt.hasNext()) {
            revNames.add(revIt.next().name());
        }
        assert List.of("Levitating", "Hotel California", "Blinding Lights", "Bohemian Rhapsody").equals(revNames);

        // 3. Case-insensitive genre-filtered traversal + idempotent hasNext()
        MusicIterator<Track> rockIt = playlist.genreIterator("rock");
        assert rockIt.hasNext();
        assert rockIt.hasNext(); // repeated calls must not skip t1
        assert rockIt.hasNext();
        assert t1.equals(rockIt.next());
        assert rockIt.hasNext();
        assert t3.equals(rockIt.next());
        assert !rockIt.hasNext();
        assertThrows(NoSuchElementException.class, rockIt::next, "genre exhausted");

        // 4. Independent simultaneous cursors
        MusicIterator<Track> c1 = playlist.sequentialIterator();
        MusicIterator<Track> c2 = playlist.genreIterator("POP");
        assert t1.equals(c1.next());
        assert t2.equals(c2.next());
        assert t2.equals(c1.next());
        assert t4.equals(c2.next());
        assert !c2.hasNext();
        assert t3.equals(c1.next());

        // 5. Safe iterator remove() + IllegalStateException guards
        MusicIterator<Track> remSeq = playlist.sequentialIterator();
        assertThrows(IllegalStateException.class, remSeq::remove, "remove before next");
        assert t1.equals(remSeq.next());
        assert t2.equals(remSeq.next());
        remSeq.remove(); // removes t2 safely
        assertThrows(IllegalStateException.class, remSeq::remove, "double remove");
        assert t3.equals(remSeq.next());
        assert playlist.size() == 3;

        // Safe remove() on GenreIterator
        MusicIterator<Track> remGenre = playlist.genreIterator("ROCK");
        assert t1.equals(remGenre.next());
        remGenre.remove(); // removes t1 safely
        assert t3.equals(remGenre.next());
        assert !remGenre.hasNext();
        assert playlist.size() == 2;

        // 6. Fail-fast ConcurrentModificationException on external modification
        MusicIterator<Track> failFastIt = playlist.sequentialIterator();
        assert t3.equals(failFastIt.next());
        playlist.addTrack(t1);
        assertThrows(ConcurrentModificationException.class, failFastIt::hasNext, "fail-fast after external add");

        // 7. Empty playlist & zero-match genre
        Playlist empty = new Playlist();
        MusicIterator<Track> emptyIt = empty.sequentialIterator();
        assert !emptyIt.hasNext();
        assertThrows(NoSuchElementException.class, emptyIt::next, "empty playlist next");

        MusicIterator<Track> noMatch = playlist.genreIterator("Jazz");
        assert !noMatch.hasNext();
        assertThrows(NoSuchElementException.class, noMatch::next, "zero-match genre next");

        // 8. Defensive validation guards
        assertThrows(IllegalArgumentException.class, () -> new Track(" ", "Artist", "Rock", 100), "blank name");
        assertThrows(IllegalArgumentException.class, () -> new Track("Song", null, "Rock", 100), "null artist");
        assertThrows(IllegalArgumentException.class, () -> new Track("Song", "Artist", "", 100), "blank genre");
        assertThrows(IllegalArgumentException.class, () -> new Track("Song", "Artist", "Rock", 0), "zero time");
        assertThrows(IllegalArgumentException.class, () -> playlist.addTrack(null), "null track");
        assertThrows(IllegalArgumentException.class, () -> playlist.genreIterator("  "), "blank genre filter");

        System.out.println("All IteratorDemo assertions passed!");
    }
}
