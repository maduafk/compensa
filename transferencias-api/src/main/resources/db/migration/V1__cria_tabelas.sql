create table cooperativa (
    codigo varchar(4) primary key,
    nome   varchar(80) not null
);

create table transferencia (
    id        uuid primary key,
    origem    varchar(4) not null references cooperativa (codigo),
    destino   varchar(4) not null references cooperativa (codigo),
    valor     numeric(15, 2) not null check (valor > 0),
    status    varchar(20) not null,
    criada_em timestamptz not null,
    check (origem <> destino)
);

create index idx_transferencia_criada_em on transferencia (criada_em desc);

-- eventos que ainda precisam ir pro rabbit
create table evento_saida (
    id           uuid primary key,
    rota         varchar(80) not null,
    conteudo     text not null,
    criado_em    timestamptz not null,
    publicado_em timestamptz
);

create index idx_evento_saida_pendente on evento_saida (criado_em) where publicado_em is null;

-- nomes inventados, só pra ter com o que testar
insert into cooperativa (codigo, nome) values
    ('0101', 'Coop Cerrado'),
    ('0202', 'Coop Ipê'),
    ('0303', 'Coop Araguaia'),
    ('0404', 'Coop Pequi');
