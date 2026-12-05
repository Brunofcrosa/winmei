create table projetos_funcionarios (
    projeto_id bigint not null references projetos(id) on delete cascade,
    funcionario_id bigint not null references funcionarios(id),
    primary key (projeto_id, funcionario_id)
);

create index idx_projetos_funcionarios_funcionario_id
    on projetos_funcionarios (funcionario_id);

insert into projetos_funcionarios (projeto_id, funcionario_id)
select id, funcionario_id from projetos where funcionario_id is not null;

alter table projetos drop constraint fk_projetos_funcionario;
drop index idx_projetos_funcionario_id;
alter table projetos drop column funcionario_id;
