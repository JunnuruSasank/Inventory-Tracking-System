package jatin_Reddy;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

class InvalidPriceException extends Exception {
    public InvalidPriceException(String msg) {
        super(msg);
    }
}
class InvalidExpiryDateException extends Exception {
    public InvalidExpiryDateException(String msg) {
        super(msg);
    }
}
class Product {

    private String name;
    private String manufacturer;
    private double price;
    private int expDay, expMonth, expYear;

    public Product(String n, String manu, double p, int d, int m, int y) {
        name = n;
        manufacturer = manu;
        price = p;
        expDay = d;
        expMonth = m;
        expYear = y;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getExpDay() {
        return expDay;
    }

    public int getExpMonth() {
        return expMonth;
    }

    public int getExpYear() {
        return expYear;
    }

    public String filestring() {
        return name + " " + manufacturer + " " + price + " "
             + expDay + " " + expMonth + " " + expYear;
    }

    public void display() {
        System.out.println(
            "Name: " + name +
            " | Manufacturer: " + manufacturer +
            " | Price: " + price +
            " | Expiry: " + expDay + "/" + expMonth + "/" + expYear
        );
    }
}

public class Topend {

    static Product[] inventory = new Product[100];
    static int count = 0;

    static final String DATA =
        "C:\\Users\\Sashank\\OneDrive\\Desktop\\inventory.txt";

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        int choice;

        System.out.print("Enter Current Day: ");
        int curDay = sc.nextInt();

        System.out.print("Enter Current Month: ");
        int curMonth = sc.nextInt();

        System.out.print("Enter Current Year: ");
        int curYear = sc.nextInt();

        do {
            System.out.println("\n===== MENU =====");
            System.out.println("1. Add product and save to file");
            System.out.println("2. Display all products");
            System.out.println("3. Search product");
            System.out.println("4. Sort by expiry date");
            System.out.println("5. Generate expiry report");
            System.out.println("6. Exit");
            System.out.print("Enter choice: ");

            choice = sc.nextInt();

            switch (choice) {

                case 1:
                    addProductAndSave(sc);
                    break;

                case 2:
                    displayAll();
                    break;

                case 3:
                    System.out.print("Enter product name: ");
                    searchProduct(sc.next());
                    break;

                case 4:
                    sortByExpiry();
                    break;

                case 5:
                    generateReport(curDay, curMonth, curYear);
                    break;

                case 6:
                    System.out.println("Exiting program...");
                    break;

                default:
                    System.out.println("Invalid choice");
            }

        } while (choice != 6);

        sc.close();
    }
    static void addProductAndSave(Scanner sc) {

        if (count >= inventory.length) {
            System.out.println("Inventory full");
            return;
        }

        try {
            System.out.print("Product Name: ");
            String name = sc.next();

            System.out.print("Manufacturer: ");
            String manu = sc.next();

            System.out.print("Price: ");
            double price = sc.nextDouble();

            if (price <= 0) {
                throw new InvalidPriceException("Price must be greater than zero");
            }

            System.out.print("Expiry Day: ");
            int d = sc.nextInt();

            System.out.print("Expiry Month: ");
            int m = sc.nextInt();

            System.out.print("Expiry Year: ");
            int y = sc.nextInt();

            if (d < 1 || d > 31 || m < 1 || m > 12 || y < 2020) {
                throw new InvalidExpiryDateException("Invalid expiry date entered");
            }

            Product p = new Product(name, manu, price, d, m, y);
            inventory[count] = p;
            count++;

            FileWriter fw = new FileWriter(DATA, true);
            fw.write(p.filestring() + "\n");
            fw.close();

            System.out.println("Product saved to file");

        } catch (InvalidPriceException e) {
            System.out.println("Error: " + e.getMessage());

        } catch (InvalidExpiryDateException e) {
            System.out.println("Error: " + e.getMessage());

        } catch (IOException e) {
            System.out.println("File writing error");
        }
    }
    static void displayAll() {
        if (count == 0) {
            System.out.println("Inventory empty");
            return;
        }

        for (int i = 0; i < count; i++) {
            inventory[i].display();
        }
    }

    static void searchProduct(String name) {
        for (int i = 0; i < count; i++) {
            if (inventory[i].getName().equalsIgnoreCase(name)) {
                System.out.println("Product found:");
                inventory[i].display();
                return;
            }
        }
        System.out.println("Product not found");
    }
    static void sortByExpiry() {
        for (int i = 0; i < count - 1; i++) {
            for (int j = 0; j < count - i - 1; j++) {
                Product a = inventory[j];
                Product b = inventory[j + 1];
                if (a.getExpYear() > b.getExpYear() ||
                   (a.getExpYear() == b.getExpYear() &&
                    a.getExpMonth() > b.getExpMonth()) ||
                   (a.getExpYear() == b.getExpYear() &&
                    a.getExpMonth() == b.getExpMonth() &&
                    a.getExpDay() > b.getExpDay())) {
                    inventory[j] = b;
                    inventory[j + 1] = a;
                }
            }
        }
        System.out.println("Products sorted by expiry date");
    }
    static void generateReport(int d, int m, int y) {
        double loss = 0;
        try {
            FileWriter fw =
              new FileWriter("C:\\Users\\Sashank\\OneDrive\\Desktop\\report.txt");
            fw.write("----- EXPIRY REPORT -----\n");
            for (int i = 0; i < count; i++) {
                Product p = inventory[i];
                if (p.getExpYear() < y ||
                   (p.getExpYear() == y && p.getExpMonth() < m) ||
                   (p.getExpYear() == y && p.getExpMonth() == m &&
                    p.getExpDay() < d)) {

                    fw.write("Expired: " + p.getName()
                            + " Loss: " + p.getPrice() + "\n");
                    loss += p.getPrice();
                }
            }
            fw.write("Total Loss: " + loss);
            fw.close();
            System.out.println("Expiry report generated");
        } catch (IOException e) {
            System.out.println("Error generating report");
        }
    }
}
