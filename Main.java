
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

// ABSTRACT PARENT CLASS
abstract class Transaction {

    private double amount;
    private String description;

    public Transaction(double amount, String description) {
        this.amount = amount;
        this.description = description;
    }

    public double getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    // Abstract method
    public abstract void displayDetails();
}

// INCOME CLASS
class Income extends Transaction {

    public Income(double amount) {
        super(amount, "Monthly Income");
    }

    @Override
    public void displayDetails() {
        System.out.println("Income: Rs. " + getAmount());
    }
}

// EXPENSE CLASS
class Expense extends Transaction {

    private String category;

    public Expense(String category, double amount) {
        super(amount, "Expense");
        this.category = category;
    }

    public String getCategory() {
        return category;
    }

    @Override
    public void displayDetails() {
        System.out.println(category + ": Rs. " + getAmount());
    }
}

// EXPENSE TRACKER CLASS
class ExpenseTracker {

    private Income income;
    private ArrayList<Expense> expenses;

    public ExpenseTracker(Income income) {
        this.income = income;
        expenses = new ArrayList<>();
    }

    // Add an expense
    public void addExpense(String category, double amount) {

        Expense expense = new Expense(category, amount);

        expenses.add(expense);

        System.out.println("Expense added successfully!");
    }

    // Calculate total expenses
    public double calculateTotalExpenses() {

        double total = 0;

        for (Expense expense : expenses) {
            total = total + expense.getAmount();
        }

        return total;
    }

    // Calculate savings
    public double calculateSavings() {

        return income.getAmount() - calculateTotalExpenses();
    }

    // Calculate savings percentage
    public double calculateSavingsPercentage() {

        if (income.getAmount() == 0) {
            return 0;
        }

        return (calculateSavings() / income.getAmount()) * 100;
    }

    // Display category-wise expenses
    public void showCategoryWiseExpenses() {

        HashMap<String, Double> categoryTotals = new HashMap<>();

        for (Expense expense : expenses) {

            String category = expense.getCategory();
            double amount = expense.getAmount();

            if (categoryTotals.containsKey(category)) {

                double oldAmount = categoryTotals.get(category);
                categoryTotals.put(category, oldAmount + amount);

            } else {

                categoryTotals.put(category, amount);
            }
        }

        System.out.println("\n--- CATEGORY-WISE EXPENSES ---");

        for (String category : categoryTotals.keySet()) {

            System.out.println(category + ": Rs. "
                    + categoryTotals.get(category));
        }
    }

    // Display all transactions using polymorphism
    public void showAllTransactions() {

        ArrayList<Transaction> transactions = new ArrayList<>();

        transactions.add(income);

        for (Expense expense : expenses) {
            transactions.add(expense);
        }

        System.out.println("\n--- ALL TRANSACTIONS ---");

        for (Transaction transaction : transactions) {
            transaction.displayDetails();
        }
    }

    // Display monthly report
    public void showMonthlyReport() {

        System.out.println("\n===== MONTHLY EXPENSE REPORT =====");

        System.out.println("Monthly Income: Rs. "
                + income.getAmount());

        System.out.println("Total Expenses: Rs. "
                + calculateTotalExpenses());

        System.out.println("Remaining Savings: Rs. "
                + calculateSavings());

        System.out.println("Savings Percentage: "
                + calculateSavingsPercentage() + "%");

        if (calculateSavings() < 0) {

            System.out.println("WARNING: Expenses exceed income!");

        } else {

            System.out.println("You are within your monthly income.");
        }

        showCategoryWiseExpenses();
    }
}

// MAIN CLASS
public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.println("===== MONTHLY EXPENSE TRACKER =====");

        // Enter monthly income
        System.out.print("Enter your monthly income: Rs. ");
        double amount = sc.nextDouble();

        Income income = new Income(amount);

        ExpenseTracker tracker = new ExpenseTracker(income);

        int choice;

        do {

            System.out.println("\n1. Add Expense");
            System.out.println("2. View All Transactions");
            System.out.println("3. View Category-wise Expenses");
            System.out.println("4. View Monthly Report");
            System.out.println("5. Exit");

            System.out.print("Enter your choice: ");
            choice = sc.nextInt();

            switch (choice) {

                case 1:

                    sc.nextLine();

                    System.out.print("Enter expense category: ");
                    String category = sc.nextLine();

                    System.out.print("Enter expense amount: Rs. ");
                    double expenseAmount = sc.nextDouble();

                    if (expenseAmount > 0) {

                        tracker.addExpense(category, expenseAmount);

                    } else {

                        System.out.println("Enter a valid amount!");
                    }

                    break;

                case 2:

                    tracker.showAllTransactions();
                    break;

                case 3:

                    tracker.showCategoryWiseExpenses();
                    break;

                case 4:

                    tracker.showMonthlyReport();
                    break;

                case 5:

                    System.out.println("Thank you for using the tracker!");
                    break;

                default:

                    System.out.println("Invalid choice!");
            }

        } while (choice != 5);

        sc.close();
    }
}