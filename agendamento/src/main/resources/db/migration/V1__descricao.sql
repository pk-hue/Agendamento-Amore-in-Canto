CREATE TABLE Usuario(
    id BIGINT GENERATED ALWAYS as IDENTITY PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    email VARCHAR(255) NOT NULL,
    senha VARCHAR(255) NOT NULL,
    role_usuario VARCHAR(30) DEFAULT 'USER' not NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP not NULL,
    CONSTRAINT chk_role CHECK (role_usuario IN ('ADMIN', 'USER'))
);

CREATE TABLE Reserva(
    id BIGINT GENERATED ALWAYS as IDENTITY PRIMARY KEY,
    usuario_id BIGINT not NULL,
    start_date TIMESTAMP NOT NULL,
    end_date TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP not NULL,
    motivo_cancelamento VARCHAR(255) NULL,
    status VARCHAR(30) DEFAULT 'PENDENTE' NOT NULL,
    FOREIGN key(usuario_id) REFERENCES usuario(id),
    CONSTRAINT chk_status CHECK (status in ('APROVADA', 'CANCELADA', 'RECUSADA', 'PENDENTE')),
    CONSTRAINT chk_datas_validas CHECK (end_date > start_date)
);

CREATE INDEX idx_reserva_usuario_id ON Reserva(usuario_id);
CREATE UNIQUE INDEX idx_email_lower ON Usuario(LOWER(email));