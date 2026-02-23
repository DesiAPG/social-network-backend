-- 1. CREACIÓN DE TABLAS (SCHEMA)

CREATE TABLE users (
                       id BIGSERIAL PRIMARY KEY,
                       alias VARCHAR(50) UNIQUE NOT NULL,
                       password_hash VARCHAR(255) NOT NULL,
                       names VARCHAR(100) NOT NULL,
                       surnames VARCHAR(100) NOT NULL,
                       birthdate DATE NOT NULL,
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE posts (
                       id BIGSERIAL PRIMARY KEY,
                       user_id BIGINT NOT NULL,
                       message VARCHAR(500) NOT NULL,
                       publication_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       CONSTRAINT fk_post_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE likes (
                       post_id BIGINT NOT NULL,
                       user_id BIGINT NOT NULL,
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                       PRIMARY KEY (post_id, user_id),
                       CONSTRAINT fk_like_post FOREIGN KEY (post_id) REFERENCES posts(id) ON DELETE CASCADE,
                       CONSTRAINT fk_like_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 2. PROCEDIMIENTOS ALMACENADOS (PL/pgSQL)

-- Procedimiento 1: Crear publicación con fecha por defecto
CREATE OR REPLACE PROCEDURE sp_create_post(
    p_user_id BIGINT,
    p_message VARCHAR
)
LANGUAGE plpgsql
AS $$
BEGIN
INSERT INTO posts (user_id, message, publication_date)
VALUES (p_user_id, p_message, CURRENT_TIMESTAMP);
END;
$$;

-- Procedimiento 2: Toggle de Like (Inserta o elimina el like atómicamente)
CREATE OR REPLACE PROCEDURE sp_toggle_like(
    p_user_id BIGINT,
    p_post_id BIGINT
)
LANGUAGE plpgsql
AS $$
BEGIN
    IF EXISTS (SELECT 1 FROM likes WHERE user_id = p_user_id AND post_id = p_post_id) THEN
DELETE FROM likes WHERE user_id = p_user_id AND post_id = p_post_id;
ELSE
        INSERT INTO likes (user_id, post_id) VALUES (p_user_id, p_post_id);
END IF;
END;
$$;

-- 3. SEEDER (DATOS DE PRUEBA)

-- Nota: El password_hash corresponde a la contraseña 'password123' encriptada con BCrypt
INSERT INTO users (alias, password_hash, names, surnames, birthdate) VALUES
                                                                         ('duvsmarin', '$2a$12$RtC35LV6zV3MhUv.IHakOeKIYNO1k.DAF1px0RhfN/SqFsqMVGCvW', 'Duvan', 'Marin', '2001-06-09'),
                                                                         ('camacho', '$2a$12$RtC35LV6zV3MhUv.IHakOeKIYNO1k.DAF1px0RhfN/SqFsqMVGCvW', 'Camilo', 'Camacho', '2001-06-10'),
                                                                         ('juanca', '$2a$12$RtC35LV6zV3MhUv.IHakOeKIYNO1k.DAF1px0RhfN/SqFsqMVGCvW', 'Juan', 'Martin', '2002-06-09');

-- Cada usuario con al menos una publicación
INSERT INTO posts (user_id, message) VALUES
                                         (1, '¡Hello world!'),
                                         (2, 'Mi primera publicación.'),
                                         (3, 'Mis tres libros favoritos son: .');

-- Algunos likes iniciales
INSERT INTO likes (post_id, user_id) VALUES
                                         (1, 2),
                                         (1, 3),
                                         (2, 1);