import java.util.List;

public class Main {
    public static void main(String[] args) {
        DeliveryPlatform platform = new DeliveryPlatform();

        // 1. Add 7 menu items across 3 categories (includes a price tie at 180.0 for veg items)
        platform.addMenuItem(new MenuItem("M1", "Paneer Butter Masala", "Main", 260.0, true));
        platform.addMenuItem(new MenuItem("M2", "Chicken Biryani", "Main", 320.0, false));
        platform.addMenuItem(new MenuItem("M3", "Veg Hakka Noodles", "Main", 180.0, true));
        platform.addMenuItem(new MenuItem("M4", "Aloo Paratha Combo", "Main", 180.0, true));
        platform.addMenuItem(new MenuItem("D1", "Gulab Jamun", "Dessert", 90.0, true));
        platform.addMenuItem(new MenuItem("D2", "Chocolate Brownie", "Dessert", 150.0, true));
        platform.addMenuItem(new MenuItem("B1", "Cold Coffee", "Drink", 120.0, true));

        // 2. Place 5 orders across 3 restaurants and 3 customers
        platform.placeOrder("O1", "Aarav", "Spice Hub", List.of("M1", "D1"));            // 350.0
        platform.placeOrder("O2", "Meera", "Biryani House", List.of("M2", "B1"));        // 440.0
        platform.placeOrder("O3", "Aarav", "Spice Hub", List.of("M3", "M4", "D2"));      // 510.0
        platform.placeOrder("O4", "Rohan", "Wok Express", List.of("M2", "M2", "M1"));    // 900.0 (highest, will be cancelled)
        platform.placeOrder("O5", "Meera", "Wok Express", List.of("M3", "B1"));          // 300.0 (stays PLACED)

        // 3. Update order statuses (3 DELIVERED, 1 CANCELLED, 1 PLACED)
        platform.updateOrderStatus("O1", OrderStatus.PREPARING);
        platform.updateOrderStatus("O1", OrderStatus.DELIVERED);
        platform.updateOrderStatus("O2", OrderStatus.DELIVERED);
        platform.updateOrderStatus("O3", OrderStatus.DELIVERED);
        platform.cancelOrder("O4");

        // 4. Failure cases
        System.out.println("=== Failure Case Tests ===");
        try {
            platform.placeOrder("O6", "Aarav", "Spice Hub", List.of("M1", "INVALID_ID"));
        } catch (IllegalArgumentException e) {
            System.out.println("Caught expected error (unknown item): " + e.getMessage());
        }

        try {
            platform.cancelOrder("O1");
        } catch (IllegalStateException e) {
            System.out.println("Caught expected error (cancel delivered): " + e.getMessage());
        }

        // 5. Analytics outputs
        System.out.println("\n=== Categories (Alphabetical) ===");
        System.out.println(platform.getAllCategories());

        System.out.println("\n=== Veg Menu Sorted by Price (Aloo Paratha before Veg Hakka at 180.0) ===");
        for (MenuItem item : platform.getVegMenuSortedByPrice()) {
            System.out.println("  " + item);
        }

        System.out.println("\n=== Top 3 Expensive Items ===");
        for (MenuItem item : platform.getTopExpensiveItems(3)) {
            System.out.println("  " + item);
        }

        System.out.println("\n=== Orders by 'aarav' (Descending by Total) ===");
        for (Order o : platform.getOrdersByCustomer("aarav")) {
            System.out.println("  " + o.getOrderId() + " | Total: " + o.getTotalAmount() + " | Status: " + o.getStatus());
        }

        System.out.println("\n=== Total Delivered Revenue ===");
        System.out.println(platform.getTotalDeliveredRevenue());

        System.out.println("\n=== Order Count by Status ===");
        System.out.println(platform.getOrderCountByStatus());

        System.out.println("\n=== Delivered Revenue by Restaurant ===");
        System.out.println(platform.getRevenueByRestaurant());

        System.out.println("\n=== Highest Value Non-Cancelled Order ===");
        Order highest = platform.getHighestValueOrder();
        System.out.println(highest != null ? highest.getOrderId() + " (" + highest.getTotalAmount() + ")" : "None");
    }
}
