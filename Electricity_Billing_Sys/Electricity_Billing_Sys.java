import java.util.NoSuchElementException;
import java.util.Scanner;

/* ===================== Interface ===================== */

interface Bill {
    double calculateBill(double units);
    void displayRateInfo();
}

/* ===================== Tariff slab ===================== */

/**
 * One block of the tariff. Units up to and including "upperLimit" (counted
 * from the end of the previous slab) are charged at "rate" per unit.
 * Use Double.MAX_VALUE as the upper limit for the last, open-ended slab.
 */
class Slab {
    final double upperLimit;
    final double rate;

    Slab(double upperLimit, double rate) {
        this.upperLimit = upperLimit;
        this.rate = rate;
    }
}

/* ===================== Abstract base class ===================== */

abstract class Customer implements Bill {

    protected final String customerId;
    protected final String name;
    protected final String address;
    private final Slab[] slabs;
    private final double fixedCharge;

    public Customer(String customerId, String name, String address,
                    Slab[] slabs, double fixedCharge) {
        this.customerId = customerId;
        this.name = name;
        this.address = address;
        this.slabs = slabs;
        this.fixedCharge = fixedCharge;
    }

    public abstract String getCustomerType();

    /** Energy charge only (slab-based, no fixed charge). */
    public double calculateEnergyCharge(double units) {
        double charge = 0;
        double previousLimit = 0;

        for (Slab slab : slabs) {
            if (units <= previousLimit) {
                break;
            }
            double unitsInSlab = Math.min(units, slab.upperLimit) - previousLimit;
            charge += unitsInSlab * slab.rate;
            previousLimit = slab.upperLimit;
        }
        return charge;
    }

    @Override
    public double calculateBill(double units) {
        return calculateEnergyCharge(units) + fixedCharge;
    }

    @Override
    public void displayRateInfo() {
        System.out.println("Tariff Slabs:");
        double previousLimit = 0;
        for (Slab slab : slabs) {
            if (slab.upperLimit == Double.MAX_VALUE) {
                System.out.printf("  Above %-5.0f units : LKR %.2f per unit%n",
                        previousLimit, slab.rate);
            } else {
                System.out.printf("  %-5.0f - %-5.0f units : LKR %.2f per unit%n",
                        previousLimit + 1, slab.upperLimit, slab.rate);
            }
            previousLimit = slab.upperLimit;
        }
        System.out.printf("Fixed Charge : LKR %.2f%n", fixedCharge);
    }

    public void displayCustomerInfo() {
        System.out.println("\n----- Customer Information -----");
        System.out.println("Customer ID : " + customerId);
        System.out.println("Name        : " + name);
        System.out.println("Address     : " + address);
        System.out.println("Type        : " + getCustomerType());
        System.out.println("--------------------------------");
    }

    /** Prints how many units fell into each slab and what each cost. */
    public void displayBillBreakdown(double units) {
        System.out.println("\nBill Breakdown:");
        double previousLimit = 0;

        for (Slab slab : slabs) {
            if (units <= previousLimit) {
                break;
            }
            double unitsInSlab = Math.min(units, slab.upperLimit) - previousLimit;
            System.out.printf("  %8.2f units x LKR %6.2f = LKR %10.2f%n",
                    unitsInSlab, slab.rate, unitsInSlab * slab.rate);
            previousLimit = slab.upperLimit;
        }
        System.out.printf("  Energy Charge        : LKR %10.2f%n", calculateEnergyCharge(units));
        System.out.printf("  Fixed Charge         : LKR %10.2f%n", fixedCharge);
    }
}

/* ===================== Customer types ===================== */

class NormalCustomer extends Customer {
    private static final Slab[] SLABS = {
        new Slab(60, 4.50),
        new Slab(120, 9.00),
        new Slab(180, 14.00),
        new Slab(Double.MAX_VALUE, 20.00)
    };
    private static final double FIXED_CHARGE = 480.00;

    public NormalCustomer(String customerId, String name, String address) {
        super(customerId, name, address, SLABS, FIXED_CHARGE);
    }

    @Override
    public String getCustomerType() {
        return "Normal";
    }
}

class BusinessCustomer extends Customer {
    private static final Slab[] SLABS = {
        new Slab(100, 10.80),
        new Slab(300, 14.00),
        new Slab(Double.MAX_VALUE, 18.00)
    };
    private static final double FIXED_CHARGE = 600.00;

    public BusinessCustomer(String customerId, String name, String address) {
        super(customerId, name, address, SLABS, FIXED_CHARGE);
    }

    @Override
    public String getCustomerType() {
        return "Business";
    }
}

class GovernmentCustomer extends Customer {
    private static final Slab[] SLABS = {
        new Slab(100, 14.65),
        new Slab(300, 17.00),
        new Slab(Double.MAX_VALUE, 20.00)
    };
    private static final double FIXED_CHARGE = 600.00;

    public GovernmentCustomer(String customerId, String name, String address) {
        super(customerId, name, address, SLABS, FIXED_CHARGE);
    }

    @Override
    public String getCustomerType() {
        return "Government";
    }
}

/* ===================== Main program ===================== */

public class Electricity_Billing_Sys {

    private static final String[] CUSTOMER_IDS = {"101", "102", "103", "104", "105"};
    private static final String[] NAMES = {"John", "Sam", "Jake", "Kate", "Kane"};
    private static final String[] ADDRESSES = {"Colombo", "Kandy", "Galle", "Matale", "Vavuniya"};

    public static void main(String[] args) {
        try (Scanner scan = new Scanner(System.in)) {
            runMenu(scan);
        } catch (NoSuchElementException e) {
            System.out.println("\nInput closed. Exiting...");
        }
    }

    private static void runMenu(Scanner scan) {
        while (true) {
            System.out.println("==== Electricity Billing System ====");
            System.out.println("1. Calculate Customer Bill");
            System.out.println("2. Exit");
            int menuChoice = readInt(scan, "Enter your choice: ");

            if (menuChoice == 2) {
                System.out.println("Exiting... Goodbye!");
                return;
            }
            if (menuChoice != 1) {
                System.out.println("Invalid choice! Try again.\n");
                continue;
            }

            processBill(scan);
        }
    }

    private static void processBill(Scanner scan) {
        System.out.print("Enter Customer ID: ");
        String inputId = scan.nextLine().trim();

        int index = findCustomerIndex(inputId);
        if (index == -1) {
            System.out.println("Invalid Customer ID!\n");
            return;
        }

        System.out.println("1. Normal");
        System.out.println("2. Business");
        System.out.println("3. Government");
        int type = readInt(scan, "Select Customer Type: ");

        Customer customer = createCustomer(type, index);
        if (customer == null) {
            System.out.println("Invalid customer type!\n");
            return;
        }

        double units = readUnits(scan, "Enter Consumed Units: ");

        customer.displayCustomerInfo();
        customer.displayRateInfo();
        System.out.println("\nConsumed Units : " + units);
        customer.displayBillBreakdown(units);
        System.out.println("--------------------------------");
        System.out.printf("Total Bill     : LKR %.2f%n", customer.calculateBill(units));
        System.out.println("--------------------------------\n");
    }

    private static int findCustomerIndex(String id) {
        for (int i = 0; i < CUSTOMER_IDS.length; i++) {
            if (CUSTOMER_IDS[i].equals(id)) {
                return i;
            }
        }
        return -1;
    }

    private static Customer createCustomer(int type, int index) {
        String id = CUSTOMER_IDS[index];
        String name = NAMES[index];
        String address = ADDRESSES[index];

        switch (type) {
            case 1:  return new NormalCustomer(id, name, address);
            case 2:  return new BusinessCustomer(id, name, address);
            case 3:  return new GovernmentCustomer(id, name, address);
            default: return null;
        }
    }

    /* ---------- Safe input helpers ---------- */

    private static int readInt(Scanner scan, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scan.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static double readUnits(Scanner scan, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double value = Double.parseDouble(scan.nextLine().trim());
                if (value >= 0) {
                    return value;
                }
                System.out.println("Units cannot be negative.");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}
