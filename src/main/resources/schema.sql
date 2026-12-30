-- TODO 1: schema.sql에 테이블 추가
CREATE TABLE time (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    time VARCHAR(255) NOT NULL
);

/*
CREATE TABLE reservation (
                             id BIGINT NOT NULL AUTO_INCREMENT,
                             name VARCHAR(255) NOT NULL,
                             date VARCHAR(255) NOT NULL,

                            -- TODO 7: time 지우고 time_id 넣기 (+reservation table은 time이후로 )
                             time VARCHAR(255) NOT NULL,
                             FOREIGN KEY (time_id) REFERENCES time(id)
);
*/

CREATE TABLE reservation (
                             id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                             name VARCHAR(255) NOT NULL,
                             date VARCHAR(255) NOT NULL,
                             time_id BIGINT NOT NULL,
                             FOREIGN KEY (time_id) REFERENCES time(id)
);