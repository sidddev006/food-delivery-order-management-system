# Food Delivery Order Management System

A backend-focused Java CLI application for managing a food delivery catalog, customer orders, order lifecycle transitions, and sales analytics—built using **100% pure Java Collections** (no Stream API or `Optional`).

## Features

- **Menu Catalog Management:** Add and look up menu items in $O(1)$ time with duplicate-ID protection and input validation.
- **Order Lifecycle & State Guards:** Place orders across multiple restaurants, track statuses (`PLACED`, `PREPARING`, `DELIVERED`, `CANCELLED`), and prevent invalid transitions once an order is `DELIVERED` or `CANCELLED`.
- **Sorting & Filtering:**
  - Alphabetically sorted unique menu categories (`TreeSet`)
  - Vegetarian menu sorted by price ascending, with case-insensitive name tie-breaking (`Comparable`)
  - Top $N$ most expensive items (`Comparator` lambda with bounds protection)
  - Customer order history sorted by order total descending
- **Sales Analytics Dashboard:**
  - Total delivered revenue
  - Order count grouped by status
  - Delivered revenue grouped by restaurant
  - Highest-value non-cancelled order
- **Interactive CLI:** Menu-driven console interface with 6 pre-loaded sample menu items, centralized exception handling, and newline-safe `Scanner` input parsing.

## Project Structure

```text
src/
├── OrderStatus.java       # Enum: PLACED, PREPARING, DELIVERED, CANCELLED
├── MenuItem.java          # Domain model with validation, Comparable, equals/hashCode
├── Order.java             # Order entity with defensive copying & status state machine
├── DeliveryPlatform.java  # Service layer managing catalog, orders, and analytics
└── Main.java              # Interactive CLI driver with seeded sample menu
