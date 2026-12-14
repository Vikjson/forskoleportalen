CREATE TABLE blog_post
(
    id          bigint        not null auto_increment,
    child_id    bigint        not null,
    title       varchar(255)  not null,
    content     varchar(4000) not null,
    image_url   varchar(1000),
    author_id   bigint        not null,
    author_name varchar(255)  not null,
    created_at  datetime      not null,
    primary key (id)
) engine = InnoDB;