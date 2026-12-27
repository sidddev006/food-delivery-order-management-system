import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        DeliveryPlatform platform = new DeliveryPlatform();
        seedSampleMenu(platform);

        boolean running = true;
        System.out.println("=== Food Delivery Order Management CLI ===");
        System.out.println("(6 sample menu items pre-loaded: M1, M2, M3, M4, D1, B1)");

        while (running) {
            printMenu();
            int choice = readInt("Choose an option: ");

            try {
                switch (choice) {
                    case 1 -> handleAddMenuItem(platform);
                    case 2 -> handleFindMenuItem(platform);
                    case 3 -> handlePlaceOrder(platform);
                    case 4 -> handleUpdateOrderStatus(platform);
                    case 5 -> handleCancelOrder(platform);
                    case 6 -> handleShowCategories(platform);
                    case 7 -> handleShowVegMenu(platform);
                    case 8 -> handleTopExpensiveItems(platform);
                    case 9 -> handleOrdersByCustomer(platform);
                    case 10 -> handleAnalyticsDashboard(platform);
                    case 0 -> {
                        running = false;
                        System.out.println("Exiting Food Delivery CLI. Goodbye!");
                    }
                    default -> System.out.println("Invalid option. Please choose 0-10.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("\n-----------------------------------------");
        System.out.println("1.  Add Menu Item");
        System.out.println("2.  Find Menu Item by ID");
        System.out.println("3.  Place Order");
        System.out.println("4.  Update Order Status");
        System.out.println("5.  Cancel Order");
        System.out.println("6.  View All Categories");
        System.out.println("7.  View Veg Menu (Sorted by Price)");
        System.out.println("8.  View Top N Expensive Items");
        System.out.println("9.  View Orders by Customer");
        System.out.println("10. View Analytics Dashboard");
        System.out.println("0.  Exit");
        System.out.println("-----------------------------------------");
    }

    private static void handleAddMenuItem(DeliveryPlatform platform) {
        String id = readText("Item ID (e.g., M5): ");
        String name = readText("Item Name: ");
        String category = readText("Category (Main/Dessert/Drink): ");
        double price = readDouble("Price: ");
        boolean isVeg = readBoolean("Is Veg? (y/n): ");

        MenuItem item = new MenuItem(id, name, category, price, isVeg);
        platform.addMenuItem(item);
        System.out.println("Added: " + item);
    }

    private static void handleFindMenuItem(DeliveryPlatform platform) {
        String id = readText("Enter Item ID: ");
        MenuItem item = platform.findMenuItem(id);
        if (item == null) {
            System.out.println("No menu item found with ID: " + id);
        } else {
            System.out.println("Found: " + item);
        }
    }

    private static void handlePlaceOrder(DeliveryPlatform platform) {
        String orderId = readText("Order ID (e.g., O1): ");
        String customer = readText("Customer Name: ");
        String restaurant = readText("Restaurant Name: ");
        String rawIds = readText("Item IDs (comma-separated, e.g., M1, D1, B1): ");

        List<String> itemIds = new ArrayList<>();
        for (String part : rawIds.split(",")) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                itemIds.add(trimmed);
            }
        }

        Order order = platform.placeOrder(orderId, customer, restaurant, itemIds);
        System.out.println("Order placed successfully!");
        System.out.println("  " + order.getOrderId() + " | Total: " + order.getTotalAmount() + " | Status: " + order.getStatus());
    }

    private static void handleUpdateOrderStatus(DeliveryPlatform platform) {
        String orderId = readText("Order ID: ");
        String statusInput = readText("New Status (PLACED / PREPARING / DELIVERED / CANCELLED): ").toUpperCase();

        OrderStatus newStatus;
        try {
            newStatus = OrderStatus.valueOf(statusInput);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid status. Use PLACED, PREPARING, DELIVERED, or CANCELLED.");
        }

        platform.updateOrderStatus(orderId, newStatus);
        System.out.println("Order " + orderId + " updated to " + newStatus);
    }

    private static void handleCancelOrder(DeliveryPlatform platform) {
        String orderId = readText("Order ID to cancel: ");
        platform.cancelOrder(orderId);
        System.out.println("Order " + orderId + " has been cancelled.");
    }

    private static void handleShowCategories(DeliveryPlatform platform) {
        Set<String> categories = platform.getAllCategories();
        System.out.println("Categories (Alphabetical): " + categories);
    }

    private static void handleShowVegMenu(DeliveryPlatform platform) {
        List<MenuItem> vegItems = platform.getVegMenuSortedByPrice();
        if (vegItems.isEmpty()) {
            System.out.println("No veg items available.");
            return;
        }
        System.out.println("Veg Menu (Sorted by Price):");
        for (MenuItem item : vegItems) {
            System.out.println("  " + item);
        }
    }

    private static void handleTopExpensiveItems(DeliveryPlatform platform) {
        int n = readInt("How many top items to view? ");
        List<MenuItem> topItems = platform.getTopExpensiveItems(n);
        if (topItems.isEmpty()) {
            System.out.println("Menu is empty.");
            return;
        }
        System.out.println("Top " + topItems.size() + " Expensive Items:");
        for (MenuItem item : topItems) {
            System.out.println("  " + item);
        }
    }

    private static void handleOrdersByCustomer(DeliveryPlatform platform) {
        String customer = readText("Customer Name: ");
        List<Order> customerOrders = platform.getOrdersByCustomer(customer);
        if (customerOrders.isEmpty()) {
            System.out.println("No orders found for customer: " + customer);
            return;
        }
        System.out.println("Orders for " + customer + " (Highest Total First):");
        for (Order o : customerOrders) {
            System.out.println("  " + o.getOrderId() + " | Restaurant: " + o.getRestaurantName()
                    + " | Total: " + o.getTotalAmount() + " | Status: " + o.getStatus());
        }
    }

    private static void handleAnalyticsDashboard(DeliveryPlatform platform) {
        System.out.println("\n=== Analytics Dashboard ===");
        System.out.println("Total Delivered Revenue: " + platform.getTotalDeliveredRevenue());

        Map<OrderStatus, Integer> statusCounts = platform.getOrderCountByStatus();
        System.out.println("Order Count by Status:   " + (statusCounts.isEmpty() ? "No orders yet" : statusCounts));

        Map<String, Double> revByRest = platform.getRevenueByRestaurant();
        System.out.println("Revenue by Restaurant:   " + (revByRest.isEmpty() ? "No delivered orders yet" : revByRest));

        Order highest = platform.getHighestValueOrder();
        if (highest == null) {
            System.out.println("Highest Value Order:     None");
        } else {
            System.out.println("Highest Value Order:     " + highest.getOrderId()
                    + " (" + highest.getCustomerName() + " @ " + highest.getRestaurantName()
                    + ", Total: " + highest.getTotalAmount() + ", Status: " + highest.getStatus() + ")");
        }
    }

    private static void seedSampleMenu(DeliveryPlatform platform) {
        platform.addMenuItem(new MenuItem("M1", "Paneer Butter Masala", "Main", 260.0, true));
        platform.addMenuItem(new MenuItem("M2", "Chicken Biryani", "Main", 320.0, false));
        platform.addMenuItem(new MenuItem("M3", "Veg Hakka Noodles", "Main", 180.0, true));
        platform.addMenuItem(new MenuItem("M4", "Aloo Paratha Combo", "Main", 180.0, true));
        platform.addMenuItem(new MenuItem("D1", "Gulab Jamun", "Dessert", 90.0, true));
        platform.addMenuItem(new MenuItem("B1", "Cold Coffee", "Drink", 120.0, true));
    }

    // --- Safe Input Helpers (always read full lines to avoid Scanner newline bugs) ---

    private static String readText(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number (e.g., 199.50).");
            }
        }
    }

    private static boolean readBoolean(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim().toLowerCase();
            if (input.equals("y") || input.equals("yes") || input.equals("true")) {
                return true;
            }
            if (input.equals("n") || input.equals("no") || input.equals("false")) {
                return false;
            }
            System.out.println("Please enter y or n.");
        }
    }
}
