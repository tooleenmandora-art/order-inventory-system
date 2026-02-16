/*
 * Order & Inventory Management System
 * Java Console Application
 * Implemented using custom Linked Lists (no built-in collections)
 */

package javaapplication3;
import java.util.Scanner;

/* 
 * Product Node Class
 * Represents a product in the inventory linked list
 */
class Product {
    private String name;      // Product name
    private int stock;        // Available stock quantity
    private Product next;     // Reference to next product (Linked List)

    public Product(String name, int stock) {
        this.name = name;
        this.stock = stock;
        this.next = null;
    }

    public String getName() { return name; }
    public int getStock() { return stock; }
    public Product getNext() { return next; }

    public void setStock(int stock) { this.stock = stock; }
    public void setNext(Product next) { this.next = next; }
}

/*
 * Order Node Class
 * Represents a customer order in the order linked lists
 */
class Order {
    private int orderId;          // Unique order ID
    private String customerName;  // Customer name
    private String productName;   // Ordered product name
    private int quantity;         // Quantity ordered
    private String status;        // Order status (New, Completed, Cancelled)
    private Order next;           // Reference to next order (Linked List)

    public Order(int id, String name, String productName, int quantity) {
        this.orderId = id;
        this.customerName = name;
        this.productName = productName;
        this.quantity = quantity;
        this.status = "New";
        this.next = null;
    }

    public int getOrderId() { return orderId; }
    public String getCustomerName() { return customerName; }
    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public String getStatus() { return status; }
    public Order getNext() { return next; }

    public void setStatus(String status) { this.status = status; }
    public void setNext(Order next) { this.next = next; }
}

/*
 * OrderList Class
 * Manages:
 * - Current Orders
 * - Completed Orders
 * - Cancelled Orders
 * - Product Inventory
 */
class OrderList {
    private Order currentOrders = null;      // Active orders
    private Order cancelledOrders = null;    // Cancelled orders
    private Order completedOrders = null;    // Completed orders
    private Product productList = null;      // Product inventory list
    private int nextId = 1;                  // Auto-increment order ID

    // Initialize default inventory
    public void initializeInventory() {
        addProduct("Dress", 4);
        addProduct("T-Shirt", 5);
        addProduct("Skirt", 7);
        addProduct("Shoses", 6);
        addProduct("Jeans", 8);
    }

    // Add product to inventory linked list
    public void addProduct(String name, int stock) {
        Product newProduct = new Product(name, stock);

        if (productList == null) {
            productList = newProduct;
        } else {
            Product temp = productList;
            while (temp.getNext() != null) {
                temp = temp.getNext();
            }
            temp.setNext(newProduct);
        }
    }

    // Search for a product by name
    private Product findProduct(String productName) {
        Product temp = productList;
        while (temp != null) {
            if (temp.getName().equalsIgnoreCase(productName)) {
                return temp;
            }
            temp = temp.getNext();
        }
        return null;
    }

    // Check if requested quantity is available
    private boolean isProductAvailable(String productName, int quantity) {
        Product product = findProduct(productName);
        return product != null && product.getStock() >= quantity;
    }

    // Update stock (negative value reduces stock, positive increases)
    private void updateStock(String productName, int quantityChange) {
        Product product = findProduct(productName);
        if (product != null) {
            product.setStock(product.getStock() + quantityChange);
        } else {
            System.out.println(" Product not found: " + productName);
        }
    }

    // Add new order
    public void addOrder(String name, String productName, int quantity) {

        Product product = findProduct(productName);

        if (product == null) {
            System.out.println(" Product not found: " + productName);
            return;
        }

        if (!isProductAvailable(productName, quantity)) {
            System.out.printf(" Insufficient stock for '%s' (Available: %d)%n",
                                 productName, product.getStock());
            return;
        }

        int currentId = nextId;
        nextId++;

        Order newOrder = new Order(currentId, name, productName, quantity);

        // Add order to current orders list
        if (currentOrders == null) {
            currentOrders = newOrder;
        } else {
            Order temp = currentOrders;
            while (temp.getNext() != null) {
                temp = temp.getNext();
            }
            temp.setNext(newOrder);
        }

        // Reduce stock after successful order
        updateStock(productName, -quantity);

        System.out.printf(" Order #%d added - %s x %d%n",
                            newOrder.getOrderId(), productName, quantity);
    }

    // Complete the first order in queue
    public void completeOrder() {

        if (currentOrders == null) {
            System.out.println("No orders to complete");
            return;
        }

        Order fulfilled = currentOrders;
        currentOrders = currentOrders.getNext();

        fulfilled.setStatus("Completed");
        fulfilled.setNext(completedOrders);
        completedOrders = fulfilled;

        System.out.printf("Order #%d completed - Customer: %s%n",
                            fulfilled.getOrderId(), fulfilled.getCustomerName());
    }

    // Cancel order by ID
    public void cancelOrder(int id) {

        if (currentOrders == null) {
            System.out.println("No orders to cancel");
            return;
        }

        // If first order matches
        if (currentOrders.getOrderId() == id) {
            Order cancelled = currentOrders;
            currentOrders = currentOrders.getNext();

            cancelled.setStatus("Cancelled");
            cancelled.setNext(cancelledOrders);
            cancelledOrders = cancelled;

            // Restock cancelled quantity
            updateStock(cancelled.getProductName(), cancelled.getQuantity());

            System.out.printf("Order #%d cancelled - %d of %s restocked%n",
                                cancelled.getOrderId(),
                                cancelled.getQuantity(),
                                cancelled.getProductName());
            return;
        }

        // Search in linked list
        Order temp = currentOrders;
        while (temp.getNext() != null && temp.getNext().getOrderId() != id) {
            temp = temp.getNext();
        }

        if (temp.getNext() == null) {
            System.out.println("Order with ID: " + id + " not found");
        } else {
            Order cancelled = temp.getNext();
            temp.setNext(cancelled.getNext());

            cancelled.setStatus("Cancelled");
            cancelled.setNext(cancelledOrders);
            cancelledOrders = cancelled;

            updateStock(cancelled.getProductName(), cancelled.getQuantity());

            System.out.printf("Order #%d cancelled - %d of %s restocked%n",
                                cancelled.getOrderId(),
                                cancelled.getQuantity(),
                                cancelled.getProductName());
        }
    }

    // Display inventory list
    public void showInventory() {

        System.out.println("\n=== Available Products ===");

        if (productList == null) {
            System.out.println("No products currently available");
            return;
        }

        Product temp = productList;

        while (temp != null) {
            System.out.printf("%-15s | Stock: %3d%n",
                                 temp.getName(),
                                 temp.getStock());
            temp = temp.getNext();
        }
    }

    // Display orders based on type
    public void showOrders(String type) {

        Order temp = null;
        String title = "";

        switch (type.toLowerCase()) {
            case "current":
                temp = currentOrders;
                title = "Current Orders";
                break;
            case "cancelled":
                temp = cancelledOrders;
                title = "Cancelled Orders";
                break;
            case "completed":
                temp = completedOrders;
                title = "Completed Orders";
                break;
            default:
                System.out.println("Unknown order type");
                return;
        }

        System.out.println("\n=== " + title + " ===");

        if (temp == null) {
            System.out.println("No orders");
            return;
        }

        while (temp != null) {
            System.out.printf("#%-4d | %-10s | %-15s | Quantity: %3d | %-8s%n",
                                 temp.getOrderId(),
                                 temp.getCustomerName(),
                                 temp.getProductName(),
                                 temp.getQuantity(),
                                 temp.getStatus());
            temp = temp.getNext();
        }
    }
}

/*
 * Main Class
 * Console-based user interaction
 */
public class Main {

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);
        OrderList system = new OrderList();
        system.initializeInventory();

        int choice;

        // Main menu loop
        do {

            System.out.println("\nMain Menu:");
            System.out.println("1. Show Inventory");
            System.out.println("2. Create New Order");
            System.out.println("3. Complete First Order");
            System.out.println("4. Cancel Order");
            System.out.println("5. Show Current Orders");
            System.out.println("6. Show Completed Orders");
            System.out.println("7. Show Cancelled Orders");
            System.out.println("8. Exit");
            System.out.print("Choose an option: ");

            choice = input.nextInt();
            input.nextLine(); // Clear buffer

            switch (choice) {

                case 1:
                    system.showInventory();
                    break;

                case 2:
                    int repeat;
                    do {

                        // Clear screen effect
                        for (int i = 0; i < 20; i++)
                            System.out.println();

                        System.out.print("Customer name: ");
                        String customer = input.nextLine();

                        System.out.println("We have Dress, T-Shirt, Shoses, Skirt and Jeans.");

                        System.out.print("Product name: ");
                        String product = input.nextLine();

                        System.out.print("Quantity: ");
                        int qty = input.nextInt();
                        input.nextLine();

                        system.addOrder(customer, product, qty);

                        System.out.println("Enter 1 to finish : ");
                        System.out.println("Enter 2 to add another order: ");
                        repeat = input.nextInt();
                        input.nextLine();

                    } while (repeat == 2);
                    break;

                case 3:
                    system.completeOrder();
                    break;

                case 4:
                    System.out.print("Enter order ID to cancel: ");
                    int id = input.nextInt();
                    system.cancelOrder(id);
                    break;

                case 5:
                    system.showOrders("current");
                    break;

                case 6:
                    system.showOrders("completed");
                    break;

                case 7:
                    system.showOrders("cancelled");
                    break;

                case 8:
                    System.out.println("Exiting system. Thank you!");
                    break;

                default:
                    System.out.println("Invalid choice. Please try again.");
            }

        } while (choice != 8);

        input.close();
    }
}
