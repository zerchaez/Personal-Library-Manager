package com.library.ui;

import com.library.model.Book;
import com.library.model.LibraryItem;
import com.library.service.Library;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class MainFrame extends JFrame {
    private final Library library;
    private JTable bookTable;
    private DefaultTableModel tableModel;
    private JTextField titleField, authorField, yearField, searchField;
    private JComboBox<String> genreCombo;
    private List<Book> currentDisplayList;

    public MainFrame() {
        library = new Library();
        currentDisplayList = library.getAllBooks();
        initializeUI();
        refreshTable();
    }

    private void initializeUI() {
        setTitle("📖 Personal Library Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // === TOP: Search Panel ===
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search by Title/Author:"));
        searchField = new JTextField(25);
        searchPanel.add(searchField);
        JButton searchBtn = new JButton("Search");
        searchPanel.add(searchBtn);
        JButton clearSearchBtn = new JButton("Clear");
        searchPanel.add(clearSearchBtn);
        add(searchPanel, BorderLayout.NORTH);

        // === CENTER: Table ===
        String[] columns = {"ID", "Title", "Author", "Year", "Genre", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        bookTable = new JTable(tableModel);
        bookTable.setAutoCreateRowSorter(true);
        JScrollPane scrollPane = new JScrollPane(bookTable);
        add(scrollPane, BorderLayout.CENTER);

        // === WEST: Form Panel ===
        JPanel formPanel = new JPanel(new GridLayout(6, 2, 8, 8));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        formPanel.add(new JLabel("Title:"));
        titleField = new JTextField();
        formPanel.add(titleField);

        formPanel.add(new JLabel("Author:"));
        authorField = new JTextField();
        formPanel.add(authorField);

        formPanel.add(new JLabel("Year:"));
        yearField = new JTextField();
        formPanel.add(yearField);

        formPanel.add(new JLabel("Genre:"));
        String[] genres = {"Fiction", "Non-Fiction", "Science", "History", "Biography", "Fantasy", "Mystery", "Other"};
        genreCombo = new JComboBox<>(genres);
        formPanel.add(genreCombo);

        JButton addBtn = new JButton("➕ Add Book");
        formPanel.add(addBtn);
        JButton editBtn = new JButton("✏️ Edit Selected");
        formPanel.add(editBtn);

        add(formPanel, BorderLayout.WEST);

        // === SOUTH: Button Panel ===
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        JButton deleteBtn = new JButton("🗑️ Delete Selected");
        buttonPanel.add(deleteBtn);
        JButton borrowBtn = new JButton("📤 Borrow");
        buttonPanel.add(borrowBtn);
        JButton returnBtn = new JButton("📥 Return");
        buttonPanel.add(returnBtn);
        JButton clearFormBtn = new JButton("🔄 Clear Form");
        buttonPanel.add(clearFormBtn);
        add(buttonPanel, BorderLayout.SOUTH);

        // === EVENT HANDLERS ===
        addBtn.addActionListener(e -> addBook());
        editBtn.addActionListener(e -> editBook());
        deleteBtn.addActionListener(e -> deleteBook());
        searchBtn.addActionListener(e -> performSearch());
        searchField.addActionListener(e -> performSearch());
        clearSearchBtn.addActionListener(e -> {
            searchField.setText("");
            currentDisplayList = library.getAllBooks();
            refreshTable();
        });
        borrowBtn.addActionListener(e -> borrowBook());
        returnBtn.addActionListener(e -> returnBook());
        clearFormBtn.addActionListener(e -> clearForm());

        // Double-click row to show details — Polymorphism demo
        bookTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = bookTable.getSelectedRow();
                    if (row >= 0) {
                        int id = (int) tableModel.getValueAt(row, 0);
                        LibraryItem item = library.findById(id);
                        if (item != null) {
                            JOptionPane.showMessageDialog(MainFrame.this,
                                    item.getDetails(),
                                    "Book Details",
                                    JOptionPane.INFORMATION_MESSAGE);
                        }
                    }
                }
            }
        });

        // Fill form when selecting a row
        bookTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = bookTable.getSelectedRow();
                if (row >= 0 && row < currentDisplayList.size()) {
                    Book b = currentDisplayList.get(row);
                    titleField.setText(b.getTitle());
                    authorField.setText(b.getAuthor());
                    yearField.setText(String.valueOf(b.getYear()));
                    genreCombo.setSelectedItem(b.getGenre());
                }
            }
        });

        pack();
        setMinimumSize(new Dimension(800, 500));
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Book book : currentDisplayList) {
            Object[] row = {
                    book.getId(),
                    book.getTitle(),
                    book.getAuthor(),
                    book.getYear(),
                    book.getGenre(),
                    book.getStatus()
            };
            tableModel.addRow(row);
        }
    }

    private void addBook() {
        try {
            String title = titleField.getText().trim();
            String author = authorField.getText().trim();
            int year = Integer.parseInt(yearField.getText().trim());
            String genre = (String) genreCombo.getSelectedItem();

            Book newBook = new Book(title, author, year, genre);
            library.addItem(newBook);
            currentDisplayList = library.getAllBooks();
            refreshTable();
            clearForm();
            JOptionPane.showMessageDialog(this, "✅ Book added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "❌ Year must be a valid whole number!", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "❌ " + ex.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editBook() {
        int row = bookTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "⚠️ Please select a book to edit!", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            int id = (int) tableModel.getValueAt(row, 0);
            String title = titleField.getText().trim();
            String author = authorField.getText().trim();
            int year = Integer.parseInt(yearField.getText().trim());
            String genre = (String) genreCombo.getSelectedItem();

            if (library.updateBook(id, title, author, year, genre)) {
                currentDisplayList = library.getAllBooks();
                refreshTable();
                clearForm();
                JOptionPane.showMessageDialog(this, "✅ Book updated!", "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "❌ Year must be a valid whole number!", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "❌ " + ex.getMessage(), "Input Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteBook() {
        int row = bookTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "⚠️ Please select a book to delete!", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this book?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            int id = (int) tableModel.getValueAt(row, 0);
            library.removeItem(id);
            currentDisplayList = library.getAllBooks();
            refreshTable();
            clearForm();
        }
    }

    private void performSearch() {
        String keyword = searchField.getText();
        currentDisplayList = library.searchBooks(keyword);
        refreshTable();
    }

    private void borrowBook() {
        int row = bookTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "⚠️ Please select a book first!", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Book book = currentDisplayList.get(row);
        if (book.isBorrowed()) {
            JOptionPane.showMessageDialog(this, "⚠️ This book is already borrowed!", "Already Borrowed", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String name = JOptionPane.showInputDialog(this, "Enter borrower's name:");
        if (name != null && !name.trim().isEmpty()) {
            book.borrow(name.trim());
            refreshTable();
        }
    }

    private void returnBook() {
        int row = bookTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "⚠️ Please select a book first!", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Book book = currentDisplayList.get(row);
        if (!book.isBorrowed()) {
            JOptionPane.showMessageDialog(this, "⚠️ This book is already available!", "Not Borrowed", JOptionPane.WARNING_MESSAGE);
            return;
        }
        book.returnItem();
        refreshTable();
    }

    private void clearForm() {
        titleField.setText("");
        authorField.setText("");
        yearField.setText("");
        genreCombo.setSelectedIndex(0);
        bookTable.clearSelection();
    }
}
