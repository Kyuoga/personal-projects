package projects.sandbox.java;

import java.io.*;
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

    }
    /**
     * Adds an expense to the expenses.txt file.
     *
     * @param expenseName   The name of the expense.
     * @param expenseAmount The amount of the expense.
     * @return A confirmation message indicating the expense was added successfully.
     * @throws Exception If there is an error writing to the file or if the expense name is invalid.
     */
    public static String addExpense(String expenseName, double expenseAmount) throws Exception {
        if (expenseName == null || expenseName.trim().isEmpty()) {
            throw new IllegalArgumentException("Expense name cannot be empty.");
        }
        String cleanName = expenseName.trim().replace(",", " ");
        try (PrintWriter out = new PrintWriter(new BufferedWriter(new FileWriter("expenses.txt", true)))) {
            out.println(cleanName + "," + expenseAmount);
            return "Expense added successfully: " + cleanName + " - $" + expenseAmount;
        } catch (IOException e) {
            throw new Exception("Error writing to file: " + e.getMessage());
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


}
