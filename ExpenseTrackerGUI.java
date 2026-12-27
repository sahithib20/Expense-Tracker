import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class ExpenseTrackerGUI extends JFrame {

    private ExpenseTracker tracker = new ExpenseTracker();

    private JTextField nameField = new JTextField();
    private JTextField amountField = new JTextField();
    private JTextField dateField = new JTextField();

    private JComboBox<String> categoryBox = new JComboBox<>(
            new String[]{"Food", "Travel", "Shopping", "Education",
                    "Bills", "Entertainment", "Health", "Other"}
    );

    private JButton addButton = new JButton("Add Expense");
    private JLabel totalLabel = new JLabel("Total Expense: $0.00");

    private DefaultTableModel tableModel;
    private JTable expenseTable;

    // Keeps track of the actual expenses shown in the table
    private ArrayList<Expense> displayedExpenses = new ArrayList<>();

    // Expense currently being edited
    private Expense editingExpense = null;


    public ExpenseTrackerGUI() {

        try {
            tracker.loadExpenses();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Could not load saved expenses."
            );
        }

        createGUI();
        refreshTable();
    }


    private void createGUI() {

        setTitle("Expense Tracker");
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        // ---------- TOP ----------

        JLabel title = new JLabel(
                "EXPENSE TRACKER",
                SwingConstants.CENTER
        );
        title.setFont(new Font("Arial", Font.BOLD, 28));

        JPanel inputPanel = new JPanel(
                new GridLayout(2, 5, 10, 10)
        );

        inputPanel.add(new JLabel("Expense Name"));
        inputPanel.add(new JLabel("Category"));
        inputPanel.add(new JLabel("Amount"));
        inputPanel.add(new JLabel("Date"));
        inputPanel.add(new JLabel(""));

        dateField.setText(today());

        inputPanel.add(nameField);
        inputPanel.add(categoryBox);
        inputPanel.add(amountField);
        inputPanel.add(dateField);
        inputPanel.add(addButton);

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(inputPanel, BorderLayout.CENTER);

        mainPanel.add(topPanel, BorderLayout.NORTH);


        // ---------- TABLE ----------

        tableModel = new DefaultTableModel(
                new String[]{"Name", "Category", "Amount", "Date"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        expenseTable = new JTable(tableModel);
        expenseTable.setRowHeight(25);

        mainPanel.add(
                new JScrollPane(expenseTable),
                BorderLayout.CENTER
        );


        // ---------- BUTTONS ----------

        JButton editButton = new JButton("Edit");
        JButton deleteButton = new JButton("Delete");
        JButton saveButton = new JButton("Save");
        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show All");
        JButton categoryButton = new JButton("Category Total");

        JPanel buttons = new JPanel();

        buttons.add(editButton);
        buttons.add(deleteButton);
        buttons.add(saveButton);
        buttons.add(searchButton);
        buttons.add(showAllButton);
        buttons.add(categoryButton);

        totalLabel.setFont(new Font("Arial", Font.BOLD, 18));

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(buttons, BorderLayout.NORTH);
        bottomPanel.add(totalLabel, BorderLayout.SOUTH);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);


        // ---------- ACTIONS ----------

        addButton.addActionListener(e -> addOrUpdate());

        editButton.addActionListener(e -> editExpense());

        deleteButton.addActionListener(e -> deleteExpense());

        saveButton.addActionListener(e -> saveExpenses());

        searchButton.addActionListener(e -> searchExpenses());

        showAllButton.addActionListener(e -> refreshTable());

        categoryButton.addActionListener(e -> categoryTotal());
    }


    // Add a new expense or update an existing one
    private void addOrUpdate() {

        String name = nameField.getText().trim();
        String category = categoryBox.getSelectedItem().toString();
        String amountText = amountField.getText().trim();
        String date = dateField.getText().trim();

        if (name.isEmpty() || amountText.isEmpty() || date.isEmpty()) {
            message("Please fill all fields.");
            return;
        }

        try {

            double amount = Double.parseDouble(amountText);

            if (amount <= 0) {
                message("Amount must be greater than 0.");
                return;
            }

            Expense expense =
                    new Expense(name, category, amount, date);

            if (editingExpense != null) {

                int index =
                        tracker.getExpenses().indexOf(editingExpense);

                if (index != -1) {
                    tracker.updateExpense(index, expense);
                }

                message("Expense updated successfully!");

            } else {

                tracker.addExpense(expense);
                message("Expense added successfully!");
            }

            editingExpense = null;
            addButton.setText("Add Expense");

            clearFields();
            refreshTable();

        } catch (NumberFormatException e) {
            message("Please enter a valid amount.");
        }
    }


    // Load selected expense into the input fields
    private void editExpense() {

        int row = expenseTable.getSelectedRow();

        if (row == -1) {
            message("Please select an expense to edit.");
            return;
        }

        editingExpense = displayedExpenses.get(row);

        nameField.setText(editingExpense.getName());
        categoryBox.setSelectedItem(editingExpense.getCategory());
        amountField.setText(
                String.valueOf(editingExpense.getAmount())
        );
        dateField.setText(editingExpense.getDate());

        addButton.setText("Update Expense");
        nameField.requestFocus();
    }


    // Delete selected expense
    private void deleteExpense() {

        int row = expenseTable.getSelectedRow();

        if (row == -1) {
            message("Please select an expense to delete.");
            return;
        }

        Expense expense = displayedExpenses.get(row);

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this expense?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {

            int index =
                    tracker.getExpenses().indexOf(expense);

            if (index != -1) {
                tracker.deleteExpense(index);
            }

            editingExpense = null;
            clearFields();
            refreshTable();
        }
    }


    // Search by name or category
    private void searchExpenses() {

        JTextField searchField = new JTextField();

        int result = JOptionPane.showConfirmDialog(
                this,
                searchField,
                "Enter name or category to search:",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String keyword = searchField.getText().trim();

        ArrayList<Expense> results =
                tracker.searchExpenses(keyword);

        tableModel.setRowCount(0);
        displayedExpenses.clear();

        for (Expense expense : results) {
            displayedExpenses.add(expense);
            addRow(expense);
        }
    }


    // Show total for a category
    private void categoryTotal() {

        String category = JOptionPane.showInputDialog(
                this,
                "Enter category:"
        );

        if (category == null || category.trim().isEmpty()) {
            return;
        }

        double total =
                tracker.getCategoryTotal(category);

        message(
                "Total spent on " + category + ": $" +
                        String.format("%.2f", total)
        );
    }


    // Save expenses
    private void saveExpenses() {

        try {

            tracker.saveExpenses();

            message("Expenses saved successfully!");

        } catch (Exception e) {

            message("Error saving expenses.");
        }
    }


    // Show all expenses
    private void refreshTable() {

        tableModel.setRowCount(0);
        displayedExpenses.clear();

        for (Expense expense : tracker.getExpenses()) {

            displayedExpenses.add(expense);
            addRow(expense);
        }

        updateTotal();
    }


    // Add one expense to the table
    private void addRow(Expense expense) {

        tableModel.addRow(
                new Object[]{
                        expense.getName(),
                        expense.getCategory(),
                        "$" + String.format(
                                "%.2f",
                                expense.getAmount()
                        ),
                        expense.getDate()
                }
        );
    }


    // Update total
    private void updateTotal() {

        totalLabel.setText(
                "Total Expense: $" +
                        String.format(
                                "%.2f",
                                tracker.getTotalExpense()
                        )
        );
    }


    // Clear input fields
    private void clearFields() {

        nameField.setText("");
        amountField.setText("");
        dateField.setText(today());
        categoryBox.setSelectedIndex(0);

        editingExpense = null;
        addButton.setText("Add Expense");
    }


    // Today's date
    private String today() {

        return new SimpleDateFormat(
                "dd-MM-yyyy"
        ).format(new Date());
    }


    // Show message
    private void message(String text) {

        JOptionPane.showMessageDialog(
                this,
                text
        );
    }


    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            ExpenseTrackerGUI gui =
                    new ExpenseTrackerGUI();

            gui.setVisible(true);
        });
    }
}