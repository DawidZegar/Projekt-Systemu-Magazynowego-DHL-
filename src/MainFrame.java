import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MainFrame extends JFrame {
    private JTextField nameField, quantityField, categoryField;
    private JTable table;
    private ItemTableModel tableModel;
    private List<Item> items;

    public MainFrame() {
        setTitle("System Magazynowy");
        setSize(800, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        items = new ArrayList<>();
        tableModel = new ItemTableModel(items);
        table = new JTable(tableModel);

        JPanel formPanel = new JPanel(new GridLayout(4, 2));
        formPanel.add(new JLabel("Nazwa:"));
        nameField = new JTextField();
        formPanel.add(nameField);
        formPanel.add(new JLabel("Ilość:"));
        quantityField = new JTextField();
        formPanel.add(quantityField);
        formPanel.add(new JLabel("Kategoria:"));
        categoryField = new JTextField();
        formPanel.add(categoryField);

        JButton addButton = new JButton("Dodaj");
        addButton.addActionListener(this::addItem);
        JButton deleteButton = new JButton("Usuń zaznaczone");
        deleteButton.addActionListener(this::deleteItem);
        JButton loadButton = new JButton("Wczytaj z bazy");
        loadButton.addActionListener(e -> loadFromDatabase());

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(loadButton);

        add(formPanel, BorderLayout.WEST);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        loadFromDatabase();
    }

    private void addItem(ActionEvent e) {
        try {
            String name = nameField.getText().trim();
            int quantity = Integer.parseInt(quantityField.getText().trim());
            String category = categoryField.getText().trim();

            Item item = new Item(0, name, quantity, category);
            DatabaseManager.addItem(item);
            loadFromDatabase();

            nameField.setText("");
            quantityField.setText("");
            categoryField.setText("");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ilość musi być liczbą!", "Błąd", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Błąd bazy danych: " + ex.getMessage(), "Błąd", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteItem(ActionEvent e) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow >= 0) {
            try {
                int id = items.get(selectedRow).getId();
                DatabaseManager.deleteItem(id);
                loadFromDatabase();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Błąd: " + ex.getMessage(), "Błąd", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Zaznacz wiersz!", "Błąd", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadFromDatabase() {
        try {
            items.clear();
            items.addAll(DatabaseManager.loadItems());
            tableModel.fireTableDataChanged();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Błąd ładowania: " + e.getMessage(), "Błąd", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}