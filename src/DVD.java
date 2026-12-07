import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

public class DVD extends MediaItem {
    @Serial
    private static final long serialVersionUID = 1L;

    private String director;
    private Integer duration;
    private String genre;

    public DVD(Integer id, String title,
               String director, Integer duration, String genre) {
        super(id, title);
        this.director = Objects.requireNonNull(director, "DVD director cannot be null");
        if (duration == null || duration <= 0) {
            throw new IllegalArgumentException("DVD duration must be positive");
        }
        this.duration = duration;
        this.genre = Objects.requireNonNull(genre, "DVD genre cannot be null");
    }

    public String getDirector() {
        return director;
    }

    public void setDirector(String director) {
        this.director = Objects.requireNonNull(director, "DVD director cannot be null");
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        if (duration == null || duration <= 0) {
            throw new IllegalArgumentException("DVD duration must be positive");
        }
        this.duration = duration;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = Objects.requireNonNull(genre, "DVD genre cannot be null");
    }

    @Override
    public String toString() {
        return super.toString() + " | Director: " + director + " | Duration: " + duration + " min | Genre: " + genre;
    }
}