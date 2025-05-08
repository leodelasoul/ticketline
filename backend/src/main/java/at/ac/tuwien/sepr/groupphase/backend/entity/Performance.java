package at.ac.tuwien.sepr.groupphase.backend.entity;

import at.ac.tuwien.sepr.groupphase.backend.validators.annotations.ConsistentVenue;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "performances")
@ConsistentVenue
public class Performance {
    //String Parameters
    //TODO: set string length
    private static final int MAXGENRELENGHT = 100;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, name = "start_time")
    @Future(message = "start time must be in the future")
    @NotNull(message = "start time can't be null")
    private LocalDateTime startTime;

    @Column(nullable = false)
    @Positive(message = "Duration must be positiv")
    @NotNull(message = "Duration can't be null")
    private Integer duration;

    @Column(length = MAXGENRELENGHT)
    @Size(max = MAXGENRELENGHT, message = "Genre cannot exceed " + MAXGENRELENGHT + " characters")
    private String genre;

    @ManyToOne
    @JoinColumn(name = "stage_id", referencedColumnName = "id", nullable = false)
    @NotNull
    private Stage stage;

    @ManyToOne
    @JoinColumn(name = "event_id", referencedColumnName = "id", nullable = false)
    @NotNull
    private Event event;

    @ManyToOne
    @JoinColumn(name = "artist_id", referencedColumnName = "id", nullable = false)
    @NotNull
    private Artist artist;

    //Setters and getters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public Event getEvent() {
        return event;
    }

    public void setEvent(Event event) {
        this.event = event;
    }

    public Artist getArtist() {
        return artist;
    }

    public void setArtist(Artist artist) {
        this.artist = artist;
    }

    //Constructors
    public Performance() {
    }

    public Performance(Long id, LocalDateTime startTime, Integer duration, String genre, Stage stage, Event event, Artist artist) {
        this.id = id;
        this.startTime = startTime;
        this.duration = duration;
        this.genre = genre;
        this.stage = stage;
        this.event = event;
        this.artist = artist;
    }

    //Mandatory funktion definitions
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Performance performance = (Performance) o;
        return Objects.equals(id, performance.id) && Objects.equals(startTime, performance.startTime)
            && Objects.equals(stage, performance.stage) && Objects.equals(genre, performance.genre)
            && Objects.equals(event, performance.event) && Objects.equals(artist, performance.artist)
            && Objects.equals(duration, performance.duration);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, startTime, stage, genre, event, artist, duration);
    }

    @Override
    public String toString() {
        return "Performance{"
            + "id=" + id
            + ", start time=" + startTime
            + ", duration=" + duration
            + ", genre='" + genre + '\''
            + ", stage=" + stage
            + ", event=" + event
            + ", artist=" + artist
            + '}';
    }

    //Builder definition
    public static final class PerformanceBuilder {
        private Long id;
        private LocalDateTime startTime;
        private Integer duration;
        private String genre;
        private Stage stage;
        private Event event;
        private Artist artist;

        private PerformanceBuilder() {
        }

        public static PerformanceBuilder aPerformance() {
            return new PerformanceBuilder();
        }

        public PerformanceBuilder withId(Long id) {
            this.id = id;
            return this;
        }

        public PerformanceBuilder withStartTime(LocalDateTime startTime) {
            this.startTime = startTime;
            return this;
        }

        public PerformanceBuilder withDuration(Integer duration) {
            this.duration = duration;
            return this;
        }

        public PerformanceBuilder withGenre(String genre) {
            this.genre = genre;
            return this;
        }

        public PerformanceBuilder withStage(Stage stage) {
            this.stage = stage;
            return this;
        }

        public PerformanceBuilder withEvent(Event event) {
            this.event = event;
            return this;
        }

        public PerformanceBuilder withArtist(Artist artist) {
            this.artist = artist;
            return this;
        }

        public Performance build() {
            Performance performance = new Performance();
            performance.setId(id);
            performance.setStartTime(startTime);
            performance.setDuration(duration);
            performance.setGenre(genre);
            performance.setStage(stage);
            performance.setEvent(event);
            performance.setArtist(artist);
            return performance;
        }
    }

}
