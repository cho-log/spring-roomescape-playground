package roomescape;

public record Reservation(
        Long id,
        String name,
        String date,
        Time time
) {
    public Reservation() {
        this(null, null, null, null);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDate() {
        return date;
    }

    public Time getTime() {
        return time;
    }
}