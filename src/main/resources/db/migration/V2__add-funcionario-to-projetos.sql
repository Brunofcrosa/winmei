alter table projetos add column funcionario_id bigint;
alter table projetos add constraint fk_projetos_funcionario
    foreign key (funcionario_id) references funcionarios (id);
create index idx_projetos_funcionario_id on projetos (funcionario_id);
