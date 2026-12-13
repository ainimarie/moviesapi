CREATE TABLE movie (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    title               VARCHAR(255)  NOT NULL,
    release_year        INT           NOT NULL,
    age_limit           INT,
    rating              INT,
    synopsis            VARCHAR(2000),
    director_first_name VARCHAR(100),
    director_last_name  VARCHAR(100)
);

CREATE TABLE movie_genre (
    movie_id BIGINT      NOT NULL REFERENCES movie (id) ON DELETE CASCADE,
    position INT         NOT NULL,
    genre    VARCHAR(50) NOT NULL,
    PRIMARY KEY (movie_id, position)
);

CREATE TABLE movie_actor (
    movie_id   BIGINT       NOT NULL REFERENCES movie (id) ON DELETE CASCADE,
    position   INT          NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name  VARCHAR(100) NOT NULL,
    PRIMARY KEY (movie_id, position)
);
