
import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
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

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getDescription() {
        return description;
    }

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

    public void addExpense(String category, double amount) {
        Expense expense = new Expense(category, amount);
        expenses.add(expense);
        System.out.println("Expense added successfully!");
    }

    public double calculateTotalExpenses() {
        double total = 0;

        for (Expense expense : expenses) {
            total += expense.getAmount();
        }

        return total;
    }

    public double calculateSavings() {
        return income.getAmount() - calculateTotalExpenses();
    }

    public double calculateSavingsPercentage() {

        if (income.getAmount() == 0) {
            return 0;
        }

        return (calculateSavings() / income.getAmount()) * 100;
    }

    public void showCategoryWiseExpenses() {

        HashMap<String, Double> categoryTotals = new HashMap<>();

        for (Expense expense : expenses) {

            String category = expense.getCategory();
            double amount = expense.getAmount();

            if (categoryTotals.containsKey(category)) {
                categoryTotals.put(category,
                    categoryTotals.get(category) + amount);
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

    public void showAllTransactions() {

        ArrayList<Transaction> transactions = new ArrayList<>();

        transactions.add(income);

        for (Expense expense : expenses) {
            transactions.add(expense);
        }

        for (Transaction transaction : transactions) {
            transaction.displayDetails();
        }
    }

    public void showMonthlyReport() {

        System.out.println("\n===== MONTHLY EXPENSE REPORT =====");

        System.out.println("Monthly Income: Rs. " + income.getAmount());
        System.out.println("Total Expenses: Rs. " + calculateTotalExpenses());
        System.out.println("Remaining Savings: Rs. " + calculateSavings());
        System.out.println("Savings Percentage: "
                + calculateSavingsPercentage() + "%");

        if (calculateSavings() < 0) {
            System.out.println("WARNING: Expenses exceed income!");
        } else {
            System.out.println("You are within your monthly income.");
        }

        showCategoryWiseExpenses();
    }

    public double getIncomeAmount() {
        return income.getAmount();
    }

    public ArrayList<Expense> getExpenses() {
        return new ArrayList<>(expenses);
    }
}

// MAIN CLASS
public class Main {

    static ExpenseTracker tracker;

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        System.out.println("===== MONTHLY EXPENSE TRACKER =====");

        System.out.print("Enter your monthly income: Rs. ");
        double amount = sc.nextDouble();

        Income income = new Income(amount);
        tracker = new ExpenseTracker(income);

        HttpServer server = HttpServer.create(
            new InetSocketAddress(8080), 0
        );

        // OPEN WEBSITE
        server.createContext("/", exchange -> {

            String path = exchange.getRequestURI().getPath();

            if (path.equals("/")) {
                path = "/index.html";
            }

            try {

                byte[] data = Files.readAllBytes(
                    Paths.get("." + path)
                );

                String type = "text/plain; charset=UTF-8";

                if (path.endsWith(".html")) {
                    type = "text/html; charset=UTF-8";
                } else if (path.endsWith(".css")) {
                    type = "text/css; charset=UTF-8";
                } else if (path.endsWith(".js")) {
                    type = "application/javascript";
                }

                exchange.getResponseHeaders().set(
                    "Content-Type", type
                );

                exchange.sendResponseHeaders(200, data.length);
                exchange.getResponseBody().write(data);
                exchange.close();

            } catch (Exception e) {

                byte[] data = "File not found".getBytes();

                exchange.sendResponseHeaders(404, data.length);
                exchange.getResponseBody().write(data);
                exchange.close();
            }
        });

        // SEND REPORT TO WEBSITE
        server.createContext("/api/report", exchange -> {

            StringBuilder json = new StringBuilder();

            json.append("{");
            json.append("\"income\":").append(tracker.getIncomeAmount()).append(",");
            json.append("\"totalExpenses\":").append(tracker.calculateTotalExpenses()).append(",");
            json.append("\"savings\":").append(tracker.calculateSavings()).append(",");
            json.append("\"percentage\":").append(tracker.calculateSavingsPercentage()).append(",");
            json.append("\"expenses\":[");

            ArrayList<Expense> expenses = tracker.getExpenses();

            for (int i = 0; i < expenses.size(); i++) {

                Expense e = expenses.get(i);

                json.append("{\"category\":\"")
                    .append(e.getCategory()
                    .replace("\\", "\\\\")
                    .replace("\"", "\\\""))
                    .append("\",\"amount\":")
                    .append(e.getAmount()).append("}");

                if (i < expenses.size() - 1) {
                    json.append(",");
                }
            }

            json.append("]}");

            sendResponse(exchange, json.toString());
        });

        // RECEIVE EXPENSE FROM WEBSITE
        server.createContext("/api/expense", exchange -> {

            String body = new String(
                exchange.getRequestBody().readAllBytes(),
                StandardCharsets.UTF_8
            );

            String category = "";
            double expenseAmount = 0;

            for (String pair : body.split("&")) {

                String[] parts = pair.split("=", 2);

                if (parts.length == 2) {

                    String key = URLDecoder.decode(parts[0], "UTF-8");
                    String value = URLDecoder.decode(parts[1], "UTF-8");

                    if (key.equals("category")) {
                        category = value;
                    }

                    if (key.equals("amount")) {
                        expenseAmount = Double.parseDouble(value);
                    }
                }
            }

            if (category.trim().isEmpty() || expenseAmount <= 0) {
                sendResponse(exchange, "{\"error\":\"Invalid expense\"}");
                return;
            }

            tracker.addExpense(category, expenseAmount);

            sendResponse(exchange, "{\"message\":\"Expense added\"}");
        });

        server.start();

        System.out.println("Website running at http://localhost:8080");
        System.out.println("Keep this terminal open!");

    }

    // SEND DATA TO WEBSITE
    public static void sendResponse(
        HttpExchange exchange, String response
    ) throws IOException {

        byte[] data = response.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
            "Content-Type", "application/json"
        );

        exchange.sendResponseHeaders(200, data.length);

        exchange.getResponseBody().write(data);
        exchange.close();
    }
}
