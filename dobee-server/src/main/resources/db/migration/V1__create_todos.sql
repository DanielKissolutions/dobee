create table if not exists todos (
  id varchar(36) primary key,
  owner_id varchar(128) not null,
  title varchar(512) not null,
  completed boolean not null default false,
  scheduled_date date not null,
  estimated_minutes integer,
  priority varchar(10) not null default 'MEDIUM' check (priority in ('HIGH', 'MEDIUM', 'LOW')),
  version bigint not null default 0,
  created_at timestamp with time zone not null default current_timestamp,
  updated_at timestamp with time zone not null default current_timestamp
);

create index if not exists idx_todos_owner on todos(owner_id);
create index if not exists idx_todos_scheduled_date on todos(scheduled_date);
create index if not exists idx_todos_owner_date on todos(owner_id, scheduled_date);
create index if not exists idx_todos_created_at on todos(created_at);


