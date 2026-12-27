import java.util.*;
import java.util.List;

public class DeliveryPlatform {
    private final Map<String, MenuItem> menuCatalog = new HashMap<>();
    private final Map<String, Order> orders = new LinkedHashMap<>();
    public void addMenuItem(MenuItem item){
        if(item == null) throw new IllegalArgumentException("Menu item cannot be null");
        if(menuCatalog.containsKey(item.getItemId()))
            throw new IllegalArgumentException("Can't have duplicate item id's");
        menuCatalog.put(item.getItemId(), item);
    }
    public MenuItem  findMenuItem(String itemId){
        if(itemId == null)
            throw new IllegalArgumentException("Item id cannot be null");
        return menuCatalog.get(itemId);
    }
    public Order placeOrder(String orderId, String customerName, String restaurantName, List<String> itemIds){
        if(orderId == null || orderId.isBlank() || orders.containsKey(orderId))
            throw new IllegalArgumentException("Invalid order id");
        if(itemIds == null || itemIds.isEmpty())
            throw new IllegalArgumentException("Item ids cannot be blank");
        List<MenuItem> resolvedItems = new ArrayList<>();
        for(String id: itemIds){
            MenuItem menuItem = menuCatalog.get(id);
            if(menuItem == null){
                throw new IllegalArgumentException("Unknown item: "+id);
            }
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
        Set<String> categories = new TreeSet<>();
        for(MenuItem item: menuCatalog.values()){
            categories.add(item.getCategory());
        }
        return categories;
    }
    public List<MenuItem> getVegMenuSortedByPrice(){
        List<MenuItem> veg = new ArrayList<>();
        for(MenuItem item: menuCatalog.values()){
            if(item.isVeg()) veg.add(item);
        }
        Collections.sort(veg);
        return veg;
    }
    public List<MenuItem> getTopExpensiveItems(int n){
        if(n <= 0)
            throw new IllegalArgumentException("The total items must be positive");
        List<MenuItem> items = new ArrayList<>(menuCatalog.values());
        items.sort((a, b) -> Double.compare(b.getPrice(), a.getPrice()));
        int limit = Math.min(n, items.size());
        return new ArrayList<>(items.subList(0, limit));
    }
    public List<Order> getOrdersByCustomer(String customerName){
        if(customerName == null || customerName.isBlank())
            throw new IllegalArgumentException("Customer name cannot be blank");
        List<Order> customerOrder = new ArrayList<>();
        for(Order or: orders.values()){
            if(or.getCustomerName().equalsIgnoreCase(customerName))
                customerOrder.add(or);
        }
        customerOrder.sort((a, b)-> Double.compare(b.getTotalAmount(), a.getTotalAmount()));
        return customerOrder;
    }
    public double getTotalDeliveredRevenue(){
        double total = 0;
        for(Order or: orders.values()){
            if(or.getStatus() == OrderStatus.DELIVERED)
                total += or.getTotalAmount();
        }
        return total;
    }
    public Map<OrderStatus, Integer> getOrderCountByStatus(){
        Map<OrderStatus, Integer> counts = new HashMap<>();
        for(Order or: orders.values()){
            counts.put(or.getStatus(), counts.getOrDefault(or.getStatus(),0)+1);
        }
        return counts;
    }
    public Map<String, Double> getRevenueByRestaurant(){
        Map<String, Double> revenue = new HashMap<>();
        for(Order or: orders.values()){
            if(or.getStatus() == OrderStatus.DELIVERED){
                revenue.put(or.getRestaurantName(), revenue.getOrDefault(or.getRestaurantName(), 0.0)+ or.getTotalAmount());
            }
        }
        return revenue;
    }
    public Order getHighestValueOrder(){
        Order highest = null;
        for(Order or: orders.values()){
            if(or.getStatus() == OrderStatus.CANCELLED) continue;
            if(highest == null || or.getTotalAmount() > highest.getTotalAmount())
                highest = or;
        }
        return highest;
    }
}
