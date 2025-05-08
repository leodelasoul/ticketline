package at.ac.tuwien.sepr.groupphase.backend.entity;

import at.ac.tuwien.sepr.groupphase.backend.enums.EventType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Objects;


@Entity
@Table(name = "events")
public class Event {
    //String Parameters
    //TODO: set string length
    private static final int MAXNAMELENGHT = 100;
    private static final int MAXDESCRIPTIONLENGHT = 1000;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = MAXNAMELENGHT)
    @NotBlank(message = "Event name can't be blank")
    @Size(max = MAXNAMELENGHT, message = "Event name can't exceed " + MAXNAMELENGHT + " characters")
    private String name;

    @Column(nullable = false, length = MAXDESCRIPTIONLENGHT)
    @NotBlank(message = "Event description can't be blank")
    @Size(max = MAXDESCRIPTIONLENGHT, message = "Event name can't exceed " + MAXDESCRIPTIONLENGHT + " characters")
    private String description;

    @Column(nullable = false, length = 20)
    @NotNull(message = "Event type can't be null")
    @Enumerated(EnumType.STRING)
    private EventType type;

    @ManyToOne
    @JoinColumn(name = "venue_id", referencedColumnName = "id", nullable = false)
    private Venue venue;

    //Setters and getters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public EventType getType() {
        return type;
    }

    public void setType(EventType type) {
        this.type = type;
    }

    public Venue getVenue() {
        return venue;
    }

    public void setVenue(Venue venue) {
        this.venue = venue;
    }

    //Constructors
    public Event() {
    }

    public Event(Long id, String name, String description, EventType type, Venue venue) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.type = type;
        this.venue = venue;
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
        Event event = (Event) o;
        return Objects.equals(id, event.id) && Objects.equals(name, event.name)
            && Objects.equals(venue, event.venue) && Objects.equals(description, event.description)
            && type == event.type;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, venue, description, type);
    }

    @Override
    public String toString() {
        return "Event{"
            + "id=" + id
            + ", name='" + name + '\''
            + ", description='" + description + '\''
            + ", type='" + type + '\''
            + ", venue=" + venue
            + '}';
    }

    //Builder definition
    public static final class EventBuilder {
        private Long id;
        private String name;
        private String description;
        private EventType type;
        private Venue venue;

        private EventBuilder() {
        }

        public static EventBuilder anEvent() {
            return new EventBuilder();
        }

        public EventBuilder withId(Long id) {
            this.id = id;
            return this;
        }

        public EventBuilder withName(String name) {
            this.name = name;
            return this;
        }

        public EventBuilder withDescription(String description) {
            this.description = description;
            return this;
        }

        public EventBuilder withType(EventType type) {
            this.type = type;
            return this;
        }

        public EventBuilder withVenue(Venue venue) {
            this.venue = venue;
            return this;
        }

        public Event build() {
            Event event = new Event();
            event.setId(id);
            event.setName(name);
            event.setDescription(description);
            event.setType(type);
            event.setVenue(venue);
            return event;
        }
    }


}


