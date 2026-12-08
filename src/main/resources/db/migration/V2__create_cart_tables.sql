CREATE TABLE `carts` (
    `id` BINARY(16) NOT NULL DEFAULT(UUID_TO_BIN(UUID())),
    `date_created` DATE NOT NULL DEFAULT(CURRENT_DATE),
    PRIMARY KEY (`id`)
);

CREATE TABLE `cart_items` (
    `id` BINARY(16) NOT NULL DEFAULT(UUID_TO_BIN(UUID())),
    `quantity` INT NOT NULL DEFAULT 1,
    `cart_id` BINARY(16) NOT NULL,
    `product_id` BIGINT NOT NULL,
    PRIMARY KEY (`id`),
    CONSTRAINT `fk_cart_item_cart` FOREIGN KEY (`cart_id`) REFERENCES `carts` (`id`) ON DELETE CASCADE,
    CONSTRAINT `fk_cart_item_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`) ON DELETE CASCADE,
    CONSTRAINT `uq_cart_item_cart_product` UNIQUE (`cart_id`, `product_id`),
    CONSTRAINT `chk_cart_item_quantity` CHECK (`quantity` > 0)
);
