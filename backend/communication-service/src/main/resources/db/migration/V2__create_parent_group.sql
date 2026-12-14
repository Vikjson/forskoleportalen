CREATE TABLE parent_group
(
    id            bigint       not null auto_increment,
    name          varchar(255) not null,
    description   varchar(1000),
    created_by_id bigint,
    created_at    datetime     not null,
    primary key (id)
) engine = InnoDB;

CREATE TABLE group_member
(
    id        bigint not null auto_increment,
    group_id  bigint not null,
    user_id   bigint not null,
    user_name varchar(255),
    primary key (id),
    foreign key (group_id) references parent_group (id) on delete cascade,
    unique (group_id, user_id)
) engine = InnoDB;