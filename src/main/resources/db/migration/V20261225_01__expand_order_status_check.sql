-- Keep the database constraint in sync with com.restaurant.system.enums.OrderStatus.
ALTER TABLE orders DROP CONSTRAINT IF EXISTS orders_status_check;
ALTER TABLE orders
    ADD CONSTRAINT orders_status_check
    CHECK (status IN (
        'PENDING',
        'SUBMITTED',
        'PREPARING',
        'READY',
        'SERVED',
        'COMPLETED',
        'CANCELED'
    ));
