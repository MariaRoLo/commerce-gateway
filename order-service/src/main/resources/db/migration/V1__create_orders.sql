create table orders (
    id                  uuid                     primary key,
    customer_id         varchar(100)             not null,
    status              varchar(20)              not null,
    created_at          timestamp with time zone not null,
    paid_at             timestamp with time zone,
    tracking_number     varchar(100),
    cancellation_reason varchar(255),
    version             bigint                   not null
);

create table order_lines (
    order_id    uuid           not null references orders (id),
    line_number integer        not null,
    sku         varchar(60)    not null,
    quantity    integer        not null check (quantity > 0),
    unit_price  numeric(19, 4) not null check (unit_price >= 0),
    currency    varchar(3)     not null,
    primary key (order_id, line_number)
);
