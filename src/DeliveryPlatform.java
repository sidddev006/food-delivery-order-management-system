import java.util.*;
import java.util.stream.*;

public class DeliveryPlatform {
    private final Map<String, MenuItem> menuCatalog = new HashMap<>();
    private final Map<String, Order> orders = new LinkedHashMap<>();
    public void addMenuItem(MenuItem item){
        if(item == null) throw new IllegalArgumentException("Menu item cannot be null");
        if(menuCatalog.containsKey(item.getItemId()))
            throw new IllegalArgumentException("Can't have duplicate item id's");
        menuCatalog.put(item.getItemId(), item);
    }
    public Optional<MenuItem>  findMenuItem(String itemId){
        if(itemId == null || itemId.isBlank())
            throw new IllegalArgumentException("Item id cannot be null or empty");
        return Optional.ofNullable(menuCatalog.get(itemId));
    }
    public Order placeOrder(String orderId, String customerName, String restaurantName, List<String> itemIds){
        if(orderId == null || orderId.isBlank() || orders.containsKey(orderId))
            throw new IllegalArgumentException("Invalid order id");
        if(itemIds == null || itemIds.isEmpty())
            throw new IllegalArgumentException("Item ids cannot be blank");
        List<MenuItem> resolvedItems = new ArrayList<>();
        for(String id: itemIds){
            MenuItem menuItem = findMenuItem(id)
                    .orElseThrow(()-> new IllegalArgumentException("Unknown item: "+id));
            resolvedItems.add(menuItem);
        }
        if(customerName == null || customerName.isBlank())
            throw new IllegalArgumentException("Customer name cannot be blank");
        if(restaurantName == null || restaurantName.isBlank())
            throw new IllegalArgumentException("Restaurant name cannot be blank");
        Order order = new Order(orderId, customerName, restaurantName, resolvedItems);
        orders.put(orderId, order);
        return order;
    }
    public void updateOrderStatus(String orderId, OrderStatus newStatus){
        Order order = orders.get(orderId);
        if(order == null) throw new IllegalArgumentException("order not found: "+orderId);
        order.updateStatus(newStatus);
    }
    public void cancelOrder(String orderId){
        updateOrderStatus(orderId, OrderStatus.CANCELLED);
    }
    public Set<String> getAllCategories(){
        return menuCatalog.values().stream()
                .map(MenuItem::getCategory)
                .collect(Collectors.toCollection(TreeSet::new));
    }
    public List<MenuItem> getVegMenuSortedByPrice(){
        return menuCatalog.values().stream()
                .filter(MenuItem::isVeg)
                .sorted()
                .toList();
    }
    public List<MenuItem> getTopExpensiveItems(int n){
        if(n <= 0)
            throw new IllegalArgumentException("The total items must be positive");
        return menuCatalog.values()
                .stream()
                .sorted(Comparator.comparingDouble(MenuItem::getPrice).reversed())
                .limit(n)
                .toList();
    }
    public List<Order> getOrdersByCustomer(String customerName){
        if(customerName == null || customerName.isBlank())
            throw new IllegalArgumentException("Customer name cannot be blank");
        return orders.values()
                .stream()
                .filter(order -> customerName.equalsIgnoreCase(order.getCustomerName()))
                .sorted(Comparator.comparingDouble(Order::getTotalAmount).reversed())
                .toList();
    }
    public double getTotalDeliveredRevenue(){
        return orders.values()
                .stream()
                .filter(order -> order.getStatus() == OrderStatus.DELIVERED)
                .mapToDouble(Order::getTotalAmount)
                .sum();
    }
    public Map<OrderStatus, Long> getOrderCountByStatus(){
        return orders.values()
                .stream()
                .collect(Collectors.groupingBy(Order::getStatus , Collectors.counting()));
    }
    public Map<String, Double> getRevenueByRestaurant(){
        return orders.values()
                .stream()
                .filter(order -> order.getStatus() == OrderStatus.DELIVERED)
                .collect(Collectors.groupingBy(
                        Order::getRestaurantName,
                        Collectors.summingDouble(Order::getTotalAmount)
                ));
    }
    public Optional<Order> getHighestValueOrder(){
        return orders.values()
                .stream()
                .filter(order -> order.getStatus() != OrderStatus.CANCELLED)
                .max(Comparator.comparingDouble(Order::getTotalAmount));
    }
}
