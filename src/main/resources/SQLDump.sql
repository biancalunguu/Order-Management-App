create table client
(
    id      serial
        primary key,
    name    varchar(100) not null,
    email   varchar(100) not null
        unique,
    address varchar(200)
);

alter table client
    owner to postgres;

create table product
(
    id       serial
        primary key,
    name     varchar(100)     not null,
    quantity integer          not null
        constraint product_quantity_check
            check (quantity >= 0),
    price    double precision not null
        constraint product_price_check
            check (price >= (0)::double precision)
);

alter table product
    owner to postgres;

create table orders
(
    id         serial
        primary key,
    client_id  integer not null
        references client
            on delete cascade,
    product_id integer not null
        references product
            on delete cascade,
    quantity   integer not null
        constraint orders_quantity_check
            check (quantity > 0)
);

alter table orders
    owner to postgres;

create table log
(
    id        serial
        primary key,
    order_id  integer not null
        references orders
            on delete cascade,
    bill_text text    not null
);

alter table log
    owner to postgres;

