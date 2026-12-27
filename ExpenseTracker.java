import java.io.*;
import java.util.ArrayList;

public class ExpenseTracker {

    private ArrayList<Expense> expenses;

    public ExpenseTracker() {
        expenses = new ArrayList<>();
    }

    // Add an expense
    public void addExpense(Expense expense) {
        expenses.add(expense);
    }

    // Get all expenses
    public ArrayList<Expense> getExpenses() {
        return expenses;
    }

    // Delete an expense
    public void deleteExpense(int index) {
        if (index >= 0 && index < expenses.size()) {
            expenses.remove(index);
        }
    }

    // Update an expense
    public void updateExpense(int index, Expense expense) {
        if (index >= 0 && index < expenses.size()) {
            expenses.set(index, expense);
        }
    }

    // Calculate total expenses
    public double getTotalExpense() {

        double total = 0;

        for (Expense expense : expenses) {
            total += expense.getAmount();
        }

        return total;
    }

    // Calculate total for a particular category
    public double getCategoryTotal(String category) {

        double total = 0;

        for (Expense expense : expenses) {

            if (expense.getCategory().equalsIgnoreCase(category)) {
                total += expense.getAmount();
            }
        }

        return total;
    }

    // Search expenses
    public ArrayList<Expense> searchExpenses(String keyword) {

        ArrayList<Expense> results = new ArrayList<>();

        for (Expense expense : expenses) {

            if (expense.getName().toLowerCase().contains(keyword.toLowerCase())
                    || expense.getCategory().toLowerCase().contains(keyword.toLowerCase())) {

                results.add(expense);
            }
        }

        return results;
    }

    // Save expenses to a file
    public void saveExpenses() throws IOException {

        ObjectOutputStream output =
                new ObjectOutputStream(
                        new FileOutputStream("expenses.dat"));

        output.writeObject(expenses);

        output.close();
    }

    // Load expenses from a file
    @SuppressWarnings("unchecked")
    public void loadExpenses() throws IOException, ClassNotFoundException {

        File file = new File("expenses.dat");

        if (!file.exists()) {
            return;
        }

        ObjectInputStream input =
                new ObjectInputStream(
                        new FileInputStream(file));

        expenses = (ArrayList<Expense>) input.readObject();

        input.close();
    }
}