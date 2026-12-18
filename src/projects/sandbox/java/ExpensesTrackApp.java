package projects.sandbox.java;

import java.io.*;
import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * The ExpensesTrackApp class provides functionality to track expenses by allowing users to add expenses and load them from a file.
 * It maintains a list of expense names and amounts, and supports saving new expenses to a text file.
 */

public class ExpensesTrackApp {
    static final int MAX_ITEMS = 100;
    static String[] expenseNames = new String[MAX_ITEMS];
    static double[] expenseAmounts = new double[MAX_ITEMS];
    static int count = 0;

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        loadFromFile();
        int userChoice = 0;

        boolean running = true;
        while (running) {
            printMenu();
            try {
                userChoice = sc.nextInt();
                sc.nextLine();

                switch (userChoice) {
                    case 1 -> {
                        System.out.println("Please add an expense Name:");
                        String expenseName = sc.nextLine();
                        System.out.println("Please add an expense Amount:");
                        double expenseAmount = sc.nextDouble();
                        sc.nextLine();
                        try {
                            System.out.println(addExpense(expenseName, expenseAmount));
                        } catch (Exception e) {
                            System.out.println("Error adding expense: " + e.getMessage());
                        }
                    }
                    case 2 -> viewExpenses();
                    case 3 -> searchExpenses(sc);
                    case 4 -> expenseSummary();
                    case 5 -> deleteExpense(sc);
                    case 6 -> {
                        saveToFile();
                        running = false;
                    }
                    default -> System.out.println("Invalid option. Choose 1-6.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Please enter a valid number.");
                sc.nextLine();
            }
        }

    }
    /**
     * Adds a new expense to the list of recorded expenses.
     * Validates the input for expense name and amount, ensuring they meet the required criteria.
     *
     * @param expenseName   The name of the expense to be added.
     * @param expenseAmount The amount of the expense to be added.
     * @return A confirmation message indicating successful addition of the expense.
     * @throws IllegalStateException    If the maximum number of expenses has been reached.
     * @throws IllegalArgumentException If the expense name is empty or the amount is less than or equal to zero.
     */
    public static String addExpense(String expenseName, double expenseAmount) {
        if (count >= MAX_ITEMS) {
            throw new IllegalStateException("Expense list is full (max " + MAX_ITEMS + ").");
        }
        if (expenseName == null || expenseName.trim().isEmpty()) {
            throw new IllegalArgumentException("Expense name cannot be empty.");
        }
        if (expenseAmount <= 0) {
            throw new IllegalArgumentException("Expense amount must be greater than 0.");
        }

        String cleanName = expenseName.trim().replace(",", " ");
        expenseNames[count] = cleanName;
        expenseAmounts[count] = expenseAmount;
        count++;

        return "Expense added successfully: " + cleanName + " - $" + expenseAmount;
    }
    /**
     * Displays all recorded expenses in the console.
     * If no expenses are recorded, it informs the user accordingly.
     */
    public static void viewExpenses() {
        if (count == 0) {
            System.out.println("No expenses recorded.");
            return;
        }
        System.out.println("\n--- All Expenses ---");
        for (int i = 0; i < count; i++) {
            System.out.printf("%d. %s - $%.2f%n", i + 1, expenseNames[i], expenseAmounts[i]);
        }
    }
    /**
     * Searches for expenses by name and displays matching results along with the total price of those expenses.
     *
     * @param sc The Scanner object used to read user input.
     */
    public static void searchExpenses(Scanner sc) {
        double totalPrice = 0;

        System.out.println("Enter the expense name to search:");
        String searchName = sc.nextLine().trim().toLowerCase();
        boolean found = false;

        for (int i = 0; i < count; i++) {
            if (expenseNames[i].toLowerCase().contains(searchName)) {
                System.out.printf("%d. %s - $%.2f%n", i + 1, expenseNames[i], expenseAmounts[i]);
                totalPrice += expenseAmounts[i];
                found = true;
            }
        }

        if (!found) {
            System.out.println("No expenses found matching: " + searchName);
        } else {
            System.out.printf("Total Price: $%.2f%n", totalPrice);
        }
    }
    /**
     * Displays a summary of all recorded expenses, including the total expenses and the highest expense amount.
     */
    public static void expenseSummary(){
        viewExpenses();
        System.out.printf("Total Expenses: $%.2f%n", getTotalExpenses());
        System.out.printf("Highest Expense: $%.2f%n", getHighestExpense());
    }
    /**
     * Calculates and returns the total expenses recorded in the application.
     *
     * @return The total expenses as a double value.
     */
    public static double getTotalExpenses() {
        double total = 0;
        for (int i = 0; i < count; i++) {
            total += expenseAmounts[i];
        }
        return total;
    }
    /**
     * Returns the highest expense amount recorded in the application.
     *
     * @return The highest expense amount, or 0 if no expenses are recorded.
     */
    public static double getHighestExpense() {
        if (count == 0) {
            return 0;
        }
        double highest = expenseAmounts[0];
        for (int i = 1; i < count; i++) {
            if (expenseAmounts[i] > highest) {
                highest = expenseAmounts[i];
            }
        }
        return highest;
    }
    /**
     * Deletes an expense by name from the recorded expenses.
     * If the expense is found, it is removed from the list; otherwise, a message is displayed indicating no match was found.
     *
     * @param sc The Scanner object used to read user input.
     */
    public static void deleteExpense(Scanner sc) {
        System.out.println("Enter the expense name to delete:");
        String deleteName = sc.nextLine().trim().toLowerCase();
        boolean found = false;

        for (int i = 0; i < count; i++) {
            if (expenseNames[i].toLowerCase().contains(deleteName)) {
                System.out.printf("Deleting: %s - $%.2f%n", expenseNames[i], expenseAmounts[i]);
                // Shift remaining expenses left
                for (int j = i; j < count - 1; j++) {
                    expenseNames[j] = expenseNames[j + 1];
                    expenseAmounts[j] = expenseAmounts[j + 1];
                }
                count--;
                found = true;
                break;
            }
        }

        if (!found) {
            System.out.println("No expenses found matching: " + deleteName);
        }
    }
    /**
     * Loads expenses from the expenses.txt file into the application.
     * If the file does not exist, it starts fresh without any expenses.
     */
    public static void loadFromFile(){
        try (BufferedReader br = new BufferedReader(new FileReader("expenses.txt"))) {
            String line;
            while ((line = br.readLine()) != null && count < MAX_ITEMS) {
                String[] parts = line.split(",");
                if (parts.length == 2) {
                    expenseNames[count] = parts[0];
                    expenseAmounts[count] = Double.parseDouble(parts[1]);
                    count++;
                }
            }
        } catch (IOException e) {
            System.out.println("No existing expenses file found. Starting fresh.");
        }
    }
    public static void saveToFile() {
        try (PrintWriter out = new PrintWriter(new BufferedWriter(new FileWriter("expenses.txt")))) {
            for (int i = 0; i < count; i++) {
                out.println(expenseNames[i] + "," + expenseAmounts[i]);
            }
        } catch (IOException e) {
            System.out.println("Error saving expenses to file: " + e.getMessage());
        }
    }
    /**
     * Prints the main menu for the expense tracker application.
     */
    public static void printMenu() {
        System.out.println("\n--- EXPENSE TRACKER ---");
        System.out.println("1. Add Expense");
        System.out.println("2. View All");
        System.out.println("3. Search");
        System.out.println("4. Summary & Budget");
        System.out.println("5. Delete Expense");
        System.out.println("6. Save & Exit");
        System.out.print("Choice: ");
    }

}
