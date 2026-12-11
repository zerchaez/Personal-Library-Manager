package com.library.service;

import com.library.model.LibraryItem;
import com.library.model.Book;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Library {
    private final ArrayList<LibraryItem> items;

    public Library() {
        items = new ArrayList<>();
    }

    public void addItem(LibraryItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null");
        }
        items.add(item);
    }

    public boolean removeItem(int id) {
        return items.removeIf(item -> item.getId() == id);
    }

    public LibraryItem findById(int id) {
        for (LibraryItem item : items) {
            if (item.getId() == id) {
                return item;
            }
        }
        return null;
    }

    public List<LibraryItem> getAllItems() {
        return new ArrayList<>(items);
    }

    public List<Book> getAllBooks() {
        return items.stream()
                .filter(item -> item instanceof Book)
                .map(item -> (Book) item)
                .collect(Collectors.toList());
    }

    public List<Book> searchBooks(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllBooks();
        }
        String lower = keyword.trim().toLowerCase();
        return getAllBooks().stream()
                .filter(book -> book.getTitle().toLowerCase().contains(lower)
                        || book.getAuthor().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    public boolean updateBook(int id, String newTitle, String newAuthor, int newYear, String newGenre) {
        LibraryItem item = findById(id);
        if (!(item instanceof Book)) {
            return false;
        }
        Book book = (Book) item;
        book.setTitle(newTitle);
        book.setAuthor(newAuthor);
        book.setYear(newYear);
        book.setGenre(newGenre);
        return true;
    }
}
