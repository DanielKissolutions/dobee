create table if not exists todos (
  id varchar(36) primary key,
  owner_id varchar(128) not null,
  title varchar(512) not null,
  completed boolean not null default false,
  version bigint not null default 0
);
create index if not exists idx_todos_owner on todos(owner_id);


