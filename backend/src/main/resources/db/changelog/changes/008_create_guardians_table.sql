--liquibase formatted sql

--changeset dario:009-create-guardians-table
CREATE TABLE guardians (
    id uuid NOT NULL DEFAULT gen_random_uuid(),
    user_id uuid,
    name varchar(150) NOT NULL,
    relationship varchar(20) NOT NULL,
    phone varchar(20) NOT NULL,
    CONSTRAINT pk_guardians PRIMARY KEY (id),
    CONSTRAINT fk_guardians_user_id FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT uk_guardians_user_id UNIQUE (user_id),
    CONSTRAINT ck_guardians_name CHECK (btrim(name) <> ''),
    CONSTRAINT ck_guardians_phone CHECK (btrim(phone) <> ''),
    CONSTRAINT ck_guardians_relationship CHECK (relationship IN ('MOTHER', 'FATHER', 'GRANDPARENT', 'UNCLE_AUNT', 'OTHER'))
);
--rollback DROP TABLE guardians;
