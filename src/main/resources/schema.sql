CREATE TABLE time (
    id BIGINT NOT NULL AUTO_INCREMENT,
    time VARCHAR(255) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT time_value_unique UNIQUE (time)
);

CREATE TABLE reservation (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    date VARCHAR(255) NOT NULL,
    time_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    FOREIGN KEY (time_id) REFERENCES time(id),
    CONSTRAINT reservation_date_time_unique UNIQUE (date, time_id)
);
