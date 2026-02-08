import java.io.*;
import java.util.*;

// ================= INTERFACE =================
interface Category {
    String getCategoryName();
}

// ================= CUSTOM EXCEPTION =================
class InvalidQuantityException extends Exception {
    public InvalidQuantityException(String msg) {
        super(msg);
    }
}

// ================= BASE CLASS =================
abstract class Product {
    private int id;
    private String name;
    private double price;

    public Product(int id, String name, double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }

    // Encapsulation
    public int getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }

    public abstract void displayDetails();
    public abstract String toFileString(int quantity);
}

// ================= ELECTRONICS =================
class Electronics extends Product implements Category {
    private int warranty;

    public Electronics(int id, String name, double price, int warranty) {
        super(id, name, price);
        this.warranty = warranty;
    }

    @Override
    public void displayDetails() {
        System.out.println(getName() + " | Price: " + getPrice() +
                " | Warranty: " + warranty + " years");
    }

    @Override
    public String getCategoryName() {
        return "Electronics";
    }

    @Override
    public String toFileString(int quantity) {
        return "Electronics," + getName() + "," + getPrice() + "," +
                warranty + "," + quantity;
    }
}

// ================= CLOTHING =================
class Clothing extends Product implements Category {
    private String size;

    public Clothing(int id, String name, double price, String size) {
        super(id, name, price);
        this.size = size;
    }

    @Override
    public void displayDetails() {
        System.out.println(getName() + " | Price: " + getPrice() +
                " | Size: " + size);
    }

    @Override
    public String getCategoryName() {
        return "Clothing";
    }

    @Override
    public String toFileString(int quantity) {
        return "Clothing," + getName() + "," + getPrice() + "," +
                size + "," + quantity;
    }
}

// ================= CART ITEM =================
class CartItem {
    Product product;
    int quantity;

    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }
}

// ================= SHOPPING CART =================
class ShoppingCart {
    private ArrayList<CartItem> items = new ArrayList<>();

    public void addProduct(Product p, int quantity) throws InvalidQuantityException {
        if (quantity <= 0)
            throw new InvalidQuantityException("Quantity must be greater than zero!");
        items.add(new CartItem(p, quantity));
    }

    public void showCart() {
        if (items.isEmpty()) {
            System.out.println("Cart is empty.");
            return;
        }
        for (CartItem item : items) {
            item.product.displayDetails();
            System.out.println("Quantity: " + item.quantity);
        }
    }

    public ArrayList<CartItem> getItems() {
        return items;
    }
}

// ================= FILE HANDLING =================
class FileManager {
    public static void save(ArrayList<CartItem> items) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter("orders.txt", true))) {
            for (CartItem item : items) {
                bw.write(item.product.toFileString(item.quantity));
                bw.newLine();
            }
            System.out.println("Order saved to orders.txt");
        } catch (IOException e) {
            System.out.println("File saving error.");
        }
    }
}

// ================= MULTITHREADING =================
class OrderThread extends Thread {
    public void run() {
        System.out.println("\nProcessing order...");
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {}
        System.out.println("Order completed!");
    }
}

// ================= MAIN =================
public class Main {
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        ShoppingCart cart = new ShoppingCart();
        int choice;

        do {
            System.out.println("\n==== ONLINE SHOPPING SYSTEM ====");
            System.out.println("1. Electronics");
            System.out.println("2. Clothing");
            System.out.println("3. View Cart");
            System.out.println("4. Save Order");
            System.out.println("5. Place Order");
            System.out.println("0. Exit");
            System.out.print("Choose category: ");

            choice = sc.nextInt();

            try {
                switch (choice) {

                    case 1:
                        System.out.println("\n--- Electronics ---");
                        System.out.println("1. Laptop (Rs. 80000)");
                        System.out.println("2. Smartphone (Rs. 45000)");
                        System.out.print("Select item: ");
                        int eChoice = sc.nextInt();

                        System.out.print("Enter quantity: ");
                        int eqty = sc.nextInt();

                        if (eChoice == 1)
                            cart.addProduct(new Electronics(1, "Laptop", 80000, 2), eqty);
                        else if (eChoice == 2)
                            cart.addProduct(new Electronics(2, "Smartphone", 45000, 1), eqty);
                        else
                            System.out.println("Invalid item.");

                        break;

                    case 2:
                        System.out.println("\n--- Clothing ---");
                        System.out.println("1. T-Shirt (Rs. 1500)");
                        System.out.println("2. Jacket (Rs. 3500)");
                        System.out.print("Select item: ");
                        int cChoice = sc.nextInt();

                        System.out.print("Enter quantity: ");
                        int cqty = sc.nextInt();

                        if (cChoice == 1)
                            cart.addProduct(new Clothing(3, "T-Shirt", 1500, "M"), cqty);
                        else if (cChoice == 2)
                            cart.addProduct(new Clothing(4, "Jacket", 3500, "L"), cqty);
                        else
                            System.out.println("Invalid item.");

                        break;

                    case 3:
                        cart.showCart();
                        break;

                    case 4:
                        FileManager.save(cart.getItems());
                        break;

                    case 5:
                        new OrderThread().start();
                        break;

                    case 0:
                        System.out.println("Thank you for shopping!");
                        break;

                    default:
                        System.out.println("Invalid choice.");
                }

            } catch (InvalidQuantityException e) {
                System.out.println("Error: " + e.getMessage());
            }

        } while (choice != 0);

        sc.close();
    }
}