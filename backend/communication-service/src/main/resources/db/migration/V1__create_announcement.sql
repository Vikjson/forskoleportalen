
CREATE TABLE announcement
(
    id          bigint        not null auto_increment,
    title       varchar(255)  not null,
    content     varchar(4000) not null,
    target_type enum ('ALL','SCHOOL_GROUP','GROUP') not null,
    target_id   bigint,
    target_name varchar(255),
    author_id   bigint        not null,
    author_name varchar(255)  not null,
    created_at  datetime      not null,
    primary key (id)
) engine = InnoDB;


