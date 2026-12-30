CREATE TABLE reservation (
                             id BIGINT NOT NULL AUTO_INCREMENT,
                             name VARCHAR(255) NOT NULL,
                             date VARCHAR(255) NOT NULL,


                             time VARCHAR(255) NOT NULL,
                             PRIMARY KEY (id)
);

-- TODO: schema.sql에 테이블 추가
CREATE TABLE time (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    time VARCHAR(255) NOT NULL
);
