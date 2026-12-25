package roomescape.model;

public class Time {

    private final Long id;
    private final String time;

    public Time(Long id, String time) {
        this.id = id;
        this.time = time;
    }

    public Time(String time) {
        this(null, time);
    }

    public Long getId() {
        return id;
    }

    public String getTime() {
        return time;
    }
}
