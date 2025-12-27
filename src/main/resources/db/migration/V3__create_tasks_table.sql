create table tasks (
                       id bigserial primary key,
                       title varchar(255) not null,
                       description text,
                       status varchar(50) not null default 'NEW',
                       created_at timestamp not null default now(),
                       updated_at timestamp not null default now()
);
