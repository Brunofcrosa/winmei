create table projetos (
    id bigserial primary key,
    uuid uuid not null default gen_random_uuid() unique,
    nome varchar(120) not null,
    descricao text not null,
    tecnologias varchar(500),
    url_repositorio varchar(500),
    url_demonstracao varchar(500),
    imagem_url varchar(500),
    destaque boolean not null default false,
    ativo boolean not null default true
);

create table funcionarios (
    id bigserial primary key,
    uuid uuid not null default gen_random_uuid() unique,
    nome varchar(120) not null,
    cargo varchar(100) not null,
    email varchar(150) not null unique,
    biografia text,
    foto_url varchar(500),
    linkedin_url varchar(500),
    ativo boolean not null default true
);

create table noticias (
    id bigserial primary key,
    uuid uuid not null default gen_random_uuid() unique,
    titulo varchar(180) not null,
    resumo varchar(300) not null,
    conteudo text not null,
    autor varchar(120) not null,
    imagem_url varchar(500),
    data_publicacao date not null,
    publicada boolean not null default false
);
