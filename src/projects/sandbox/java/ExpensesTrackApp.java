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
                sc.nextLine(); // Clear newline buffer

                switch (userChoice) {
                    case 1 -> {
                        System.out.println("Please add an expense Name:");
                        String expenseName = sc.nextLine();
                        System.out.println("Please add an expense Amount:");
                        double expenseAmount = sc.nextDouble();
                        sc.nextLine(); // Clear newline buffer
                        try {
                            System.out.println(addExpense(expenseName, expenseAmount));
                        } catch (Exception e) {
                            System.out.println("Error adding expense: " + e.getMessage());
                        }
                    }
//                    case 2 -> viewExpenses();
//                    case 3 -> searchExpenses(sc);
//                    case 4 -> showSummary();
//                    case 5 -> deleteExpense();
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
     * Adds an expense to the expenses.txt file.
     *
     * @param expenseName   The name of the expense.
     * @param expenseAmount The amount of the expense.
     * @return A confirmation message indicating the expense was added successfully.
     * @throws Exception If there is an error writing to the file or if the expense name is invalid.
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
    static void printMenu() {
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
