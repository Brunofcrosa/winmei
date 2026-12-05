create table usuarios (
    id bigserial primary key,
    email varchar(150) not null unique,
    senha varchar(255) not null,
    perfil varchar(20) not null
);
