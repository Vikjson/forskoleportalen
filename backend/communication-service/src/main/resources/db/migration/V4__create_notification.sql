CREATE TABLE notification
(
    id         bigint        not null auto_increment,
    user_id    bigint        not null,
    title      varchar(255)  not null,
    message    varchar(1000) not null,
    link       varchar(255),
    is_read    boolean       not null default false,
    created_at datetime      not null,
    primary key (id)
) engine = InnoDB;