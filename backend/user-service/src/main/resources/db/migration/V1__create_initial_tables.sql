create table child
(
    id          bigint       not null auto_increment,
    class_id    bigint       not null,
    first_name  varchar(255) not null,
    last_name   varchar(255) not null,
    date_of_birth date,
    notes varchar(600),
    primary key (id)
) engine = InnoDB;

create table parents_children
(
    child_id bigint not null,
    user_id  bigint not null,
    primary key (child_id, user_id)
) engine = InnoDB;

create table school_group
(
    id          bigint       not null auto_increment,
    class_name  varchar(255) not null,
    description varchar(255),
    primary key (id)
) engine = InnoDB;

create table teachers_groups
(
    schoolgroup_id bigint not null,
    user_id        bigint not null,
    primary key (schoolgroup_id, user_id)
) engine = InnoDB;

create table user
(
    id            bigint       not null auto_increment,
    email         varchar(255) not null,
    password_hash varchar(255) not null,
    first_name    varchar(255) not null,
    last_name     varchar(255) not null,
    phone         varchar(255),
    role          enum ('ADMIN','PARENT','TEACHER'),
    primary key (id)
) engine = InnoDB;

alter table school_group
    add constraint UKkyh0jsoudvbstmx8tark35l3e unique (class_name);
alter table user
    add constraint UKob8kqyqqgmefl0aco34akdtpe unique (email);
alter table child
    add constraint FK22s0bag04rac4jy3khs4g0yue foreign key (class_id) references school_group (id);
alter table parents_children
    add constraint FKhinoyoqxoxak85ju6o6hh67s0 foreign key (child_id) references child (id);
alter table parents_children
    add constraint FK22dcoredeeltqmrj64q56g7u foreign key (user_id) references user (id);
alter table teachers_groups
    add constraint FK92rko7f2fvcp3ffe2vcscv81u foreign key (user_id) references user (id);
alter table teachers_groups
    add constraint FK47ubw1m7xytyut4ovjfe1pqm0 foreign key (schoolgroup_id) references school_group (id);
