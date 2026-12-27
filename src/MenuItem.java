import java.util.Objects;

public class MenuItem implements Comparable<MenuItem> {
    private final String itemId;
    private final String name;
    private final String category;
    private final double price;
    private final boolean isVeg;
    public MenuItem(String itemId, String name, String category, double price, boolean isVeg){
        if(itemId == null || itemId.isBlank())
            throw new IllegalArgumentException("Item id cannot be blank");
        this.itemId = itemId;
        if(name == null || name.isBlank())
            throw new IllegalArgumentException("Name cannot be blank");
        this.name = name;
        if(category == null || category.isBlank())
            throw new IllegalArgumentException("Category cannot be blank");
        this.category = category;
        if(price <= 0 || !Double.isFinite(price))
            throw new IllegalArgumentException("Price must be positive");
        this.price = price;
        this.isVeg = isVeg;
    }

    public double getPrice() {
        return price;
    }

    public String getCategory() {
        return category;
    }

    public String getItemId() {
        return itemId;
    }

    public String getName() {
        return name;
    }

    public boolean isVeg() {
        return isVeg;
    }
    @Override
    public int compareTo(MenuItem other){
        int priceCompare = Double.compare(this.price, other.price);
        if(priceCompare != 0){
            return priceCompare;
        }
        return this.name.compareToIgnoreCase(other.name);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof MenuItem menuItem)) return false;
        return Objects.equals(itemId, menuItem.itemId);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(itemId);
    }

    @Override
    public String toString() {
        return "MenuItem{" +
                "itemId='" + itemId + '\'' +
                ", name='" + name + '\'' +
                ", category='" + category + '\'' +
                ", price=" + price +
                ", isVeg=" + isVeg +
                '}';
    }
}
