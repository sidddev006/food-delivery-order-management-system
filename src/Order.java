import java.util.*;
import java.util.List;

public class Order {
    private final String orderId;
    private final String customerName;
    private final String restaurantName;
    private final List<MenuItem> items;
    private OrderStatus status;

    public Order(String orderId, String customerName, String restaurantName, List<MenuItem> items) {
        if (orderId == null || orderId.isBlank())
            throw new IllegalArgumentException("Order id cannot be blank");
        this.orderId = orderId;
        if (customerName == null || customerName.isBlank())
            throw new IllegalArgumentException("Customer name cannot be blank");
        this.customerName = customerName;
        if (restaurantName == null || restaurantName.isBlank())
            throw new IllegalArgumentException("Restaurant name cannot be blank");
        this.restaurantName = restaurantName;
        if (items == null || items.isEmpty())
            throw new IllegalArgumentException("Items cannot be null");
        for (MenuItem item : items) {
            if (item == null)
                throw new IllegalArgumentException("Order items cannot contain null");
        }
        this.items = new ArrayList<>(items);
        this.status = OrderStatus.PLACED;
    }

    public double getTotalAmount() {
        double totalAmount = 0;
        for (MenuItem item : items) {
            totalAmount += item.getPrice();
        }
        return totalAmount;
    }

    public List<MenuItem> getItems() {
        return List.copyOf(items);
    }

    public void updateStatus(OrderStatus newStatus){
        if(status == OrderStatus.DELIVERED || status == OrderStatus.CANCELLED)
            throw new IllegalStateException("Status cannot be changed if delivered or cancelled");
        if(newStatus == null) throw new IllegalArgumentException("Staus cannot be null");
        status = newStatus;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getRestaurantName() {
        return restaurantName;
    }

    public OrderStatus getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return "Order{" +
                "orderId='" + orderId + '\'' +
                ", customerName='" + customerName + '\'' +
                ", restaurantName='" + restaurantName + '\'' +
                ", items=" + items +
                ", status=" + status +
                '}';
    }
}