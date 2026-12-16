CREATE TABLE blog_image
(
    id             bigint      not null auto_increment,
    child_id       bigint      not null,
    content_type   varchar(50) not null,
    data           mediumblob  not null,
    uploaded_by_id bigint      not null,
    created_at     datetime    not null,
    primary key (id)
) engine = InnoDB;