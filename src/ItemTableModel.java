import javax.swing.table.AbstractTableModel;
import java.util.List;

public class ItemTableModel extends AbstractTableModel {
    private final List<Item> items;
    private final String[] columnNames = {"ID", "Nazwa", "Ilość", "Kategoria"};

    public ItemTableModel(List<Item> items) {
        this.items = items;
    }

    @Override
    public int getRowCount() { return items.size(); }
    @Override
    public int getColumnCount() { return columnNames.length; }
    @Override
    public String getColumnName(int col) { return columnNames[col]; }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Item item = items.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> item.getId();
            case 1 -> item.getName();
            case 2 -> item.getQuantity();
            case 3 -> item.getCategory();
            default -> null;
        };
    }

    public void addItem(Item item) {
        items.add(item);
        fireTableRowsInserted(items.size() - 1, items.size() - 1);
    }

    public void removeItem(int row) {
        if (row >= 0 && row < items.size()) {
            items.remove(row);
            fireTableRowsDeleted(row, row);
        }
    }
}