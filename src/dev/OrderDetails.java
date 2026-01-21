package dev;

import ddlauto.annotations.Column;
import ddlauto.annotations.Entity;
import ddlauto.annotations.Id;

@Entity(tableName = "order_details")
public class OrderDetails {

    @Id(autoIncrement = true)
    @Column(name = "order_details_id", nullable = false)
    private Integer orderDetailsId;

    @Column(name = "item_description", length = 500)
    private String itemDescription;

    @Column(name = "order_id")
    private Integer orderId;

    @Column(name = "quantity")
    private Integer quantity;

    public OrderDetails() {
    }

    public OrderDetails(String itemDescription, Integer orderId, Integer quantity) {
        this.itemDescription = itemDescription;
        this.orderId = orderId;
        this.quantity = quantity;
    }

    public Integer getOrderDetailsId() {
        return orderDetailsId;
    }

    public void setOrderDetailsId(Integer orderDetailsId) {
        this.orderDetailsId = orderDetailsId;
    }

    public String getItemDescription() {
        return itemDescription;
    }

    public void setItemDescription(String itemDescription) {
        this.itemDescription = itemDescription;
    }

    public Integer getOrderId() {
        return orderId;
    }

    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    @Override
    public String toString() {
        return "OrderDetails{" +
                "orderDetailsId=" + orderDetailsId +
                ", itemDescription='" + itemDescription + '\'' +
                ", orderId=" + orderId +
                ", quantity=" + quantity +
                '}';
    }
}
