package dev;

import ddlauto.annotations.Column;
import ddlauto.annotations.Entity;
import ddlauto.annotations.Id;

import java.math.BigInteger;

@Entity(tableName = "orders")
public class Order {
    @Id(autoIncrement = true)
    @Column(name = "order_id", nullable = false)
    BigInteger orderId;

    @Column(name = "order_date", nullable = false)
    String orderDate;

    @Column(name = "quantity")
    Integer quantity;
}
