import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

//  Class representing a Pet
 
class Pet {
    int id;
    String type;
    double price;
    int quantity;

    Pet(int id, String type, double price, int quantity) {
        this.id = id;
        this.type = type;
        this.price = price;
        this.quantity = quantity;
    }

    String getStatus() {
        return quantity > 0 ? "Available" : "Sold Out";
    }
}


// Class representing a Purchase made by a customer

class Purchase {
    Pet pet;
    int quantityBought;
    String customerName;

    Purchase(Pet pet, int quantityBought, String customerName) {
        this.pet = pet;
        this.quantityBought = quantityBought;
        this.customerName = customerName;
    }
}


// Class representing a Customer
 
class Customer {
    int id;
    String name;
    String phone;
    ArrayList<Purchase> history = new ArrayList<>();

    Customer(int id, String name, String phone) {
        this.id = id;
        this.name = name;
        this.phone = phone;
    }
}


 // Main class for the Pet Shop Management System GUI
 
public class PetShopManagement extends JFrame {
    ArrayList<Pet> pets = new ArrayList<>();
    ArrayList<Customer> customers = new ArrayList<>();
    int petIdCounter = 1;
    int custIdCounter = 1;

    DefaultTableModel petTableModel;
    DefaultTableModel historyTableModel;

    public PetShopManagement() {
        setTitle("PET SHOP MANAGEMENT SYSTEM");
        setSize(950, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        //     TITLE LABEL ON TOP
        JLabel titleLabel = new JLabel("PET SHOP", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 26));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        add(titleLabel, BorderLayout.NORTH);

        // Preloaded pets (Updated prices)
        pets.add(new Pet(petIdCounter++, "Dog", 5000, 3));
        pets.add(new Pet(petIdCounter++, "Cat", 3000, 2));
        pets.add(new Pet(petIdCounter++, "Fish", 50, 10));
        pets.add(new Pet(petIdCounter++, "Parrot", 500, 8));
        pets.add(new Pet(petIdCounter++, "Love Birds", 300, 10));
        pets.add(new Pet(petIdCounter++, "Pigeon", 800, 6));

        JTabbedPane tabs = new JTabbedPane();

        //    PETS TAB 
        JPanel petPanel = new JPanel(new BorderLayout());
        String[] petColumns = {"ID", "Type", "Price", "Quantity", "Status"};
        petTableModel = new DefaultTableModel(petColumns, 0);
        JTable petTable = new JTable(petTableModel);
        refreshPetTable();
        petPanel.add(new JScrollPane(petTable), BorderLayout.CENTER);

        JButton addPetBtn = new JButton("Add Pet");
        JButton buyPetBtn = new JButton("Buy Pet");
        JPanel petBtnPanel = new JPanel();
        petBtnPanel.add(addPetBtn);
        petBtnPanel.add(buyPetBtn);
        petPanel.add(petBtnPanel, BorderLayout.SOUTH);

        addPetBtn.addActionListener(e -> addPet());
        buyPetBtn.addActionListener(e -> buyPet(petTable));

        //  HISTORY TAB
        JPanel historyPanel = new JPanel(new BorderLayout());
        String[] historyColumns = {"Customer ID", "Name", "Phone", "Subtotal (₹)", "Tax (5%)", "Total (₹)"};
        historyTableModel = new DefaultTableModel(historyColumns, 0);
        JTable historyTable = new JTable(historyTableModel);
        refreshHistoryTable();
        historyPanel.add(new JScrollPane(historyTable), BorderLayout.CENTER);

        // Add tabs
        tabs.add("Pets", petPanel);
        tabs.add("History", historyPanel);

        add(tabs, BorderLayout.CENTER);
        setVisible(true);
    }

    // Refresh pet table
    private void refreshPetTable() {
        petTableModel.setRowCount(0);
        for (Pet p : pets) {
            petTableModel.addRow(new Object[]{p.id, p.type, p.price, p.quantity, p.getStatus()});
        }
    }

    // Refresh history table
    private void refreshHistoryTable() {
        historyTableModel.setRowCount(0);
        for (Customer c : customers) {
            double subtotal = 0;
            for (Purchase p : c.history) {
                subtotal += p.pet.price * p.quantityBought;
            }
            double tax = subtotal * 0.05;
            double total = subtotal + tax;

            historyTableModel.addRow(new Object[]{
                    c.id, c.name, c.phone, subtotal, tax, total
            });
        }
    }

    // Add a new pet
    private void addPet() {
        JTextField typeField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField quantityField = new JTextField();

        Object[] fields = {
                "Pet Type:", typeField,
                "Price:", priceField,
                "Quantity:", quantityField
        };

        int option = JOptionPane.showConfirmDialog(this, fields, "Add Pet", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                String type = typeField.getText();
                double price = Double.parseDouble(priceField.getText());
                int quantity = Integer.parseInt(quantityField.getText());
                if (price <= 0 || quantity <= 0) {
                    JOptionPane.showMessageDialog(this, "Price and Quantity must be greater than 0!");
                    return;
                }
                pets.add(new Pet(petIdCounter++, type, price, quantity));
                refreshPetTable();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input!");
            }
        }
    }

    // Buy a pet
    private void buyPet(JTable petTable) {
        int selectedRow = petTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a pet first!");
            return;
        }

        int petId = (int) petTableModel.getValueAt(selectedRow, 0);
        Pet selectedPet = pets.stream().filter(p -> p.id == petId).findFirst().orElse(null);

        if (selectedPet == null || selectedPet.quantity == 0) {
            JOptionPane.showMessageDialog(this, "Pet is sold out!");
            return;
        }

        JTextField nameField = new JTextField();
        JTextField phoneField = new JTextField();
        Object[] fields = {
                "Customer Name:", nameField,
                "Phone:", phoneField
        };

        int option = JOptionPane.showConfirmDialog(this, fields, "Customer Details", JOptionPane.OK_CANCEL_OPTION);
        if (option != JOptionPane.OK_OPTION) return;

        String custName = nameField.getText().trim();
        String custPhone = phoneField.getText().trim();
        if (custName.isEmpty() || custPhone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter valid customer details!");
            return;
        }

        Customer buyer = new Customer(custIdCounter++, custName, custPhone);
        customers.add(buyer);

        int quantityToBuy = 1;
        if (selectedPet.quantity > 1) {
            String qtyStr = JOptionPane.showInputDialog("Enter quantity (available: " + selectedPet.quantity + "):");
            try {
                quantityToBuy = Integer.parseInt(qtyStr);
                if (quantityToBuy <= 0 || quantityToBuy > selectedPet.quantity) {
                    JOptionPane.showMessageDialog(this, "Invalid quantity!");
                    return;
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid input!");
                return;
            }
        }

        selectedPet.quantity -= quantityToBuy;
        buyer.history.add(new Purchase(selectedPet, quantityToBuy, custName));

        generateReceipt(buyer, selectedPet, quantityToBuy);

        refreshPetTable();
        refreshHistoryTable();
    }

    // Generate receipt after purchase
    private void generateReceipt(Customer buyer, Pet pet, int qtyBought) {
        double subtotal = pet.price * qtyBought;
        double tax = subtotal * 0.05; // 5% GST
        double total = subtotal + tax;

        StringBuilder receipt = new StringBuilder();
        receipt.append("=========== PET SHOP RECEIPT ===========\n");
        receipt.append("Invoice No: INV-").append(System.currentTimeMillis() % 10000).append("\n");
        receipt.append("Date: ").append(java.time.LocalDate.now()).append("\n\n");
        receipt.append("Customer: ").append(buyer.name).append("\n");
        receipt.append("Phone: ").append(buyer.phone).append("\n\n");
        receipt.append("Item: ").append(pet.type).append("\n");
        receipt.append("Rate: ₹").append(pet.price).append("\n");
        receipt.append("Quantity: ").append(qtyBought).append("\n");
        receipt.append("---------------------------------------\n");
        receipt.append("Subtotal: ₹").append(subtotal).append("\n");
        receipt.append("Tax (5%): ₹").append(tax).append("\n");
        receipt.append("Total: ₹").append(total).append("\n");
        receipt.append("=======================================\n");
        receipt.append("Thank you for your purchase!\n");

        JTextArea area = new JTextArea(receipt.toString());
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Receipt", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(PetShopManagement::new);
    }
}
