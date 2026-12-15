CREATE EXTENSION IF NOT EXISTS btree_gist;

ALTER TABLE reserva ADD CONSTRAINT ex_reserva_sem_sobreposicao
    EXCLUDE USING gist(tsrange(start_date, end_date) WITH &&)
    WHERE (status = 'APROVADA');