package roomescape;

public record Time(
        Long id,
        String time
) {
    public Time() {
        this(null, null);
    }

    public Long getId() {
        return id;
    }

    public String getTime() {
        return time;
    }
}