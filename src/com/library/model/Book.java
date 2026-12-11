package com.library.model;

public class Book extends LibraryItem implements Borrowable {
    private String author;
    private String genre;
    private boolean borrowed;
    private String borrowerName;

    public Book(String title, String author, int year, String genre) {
        super(title, year);
        setAuthor(author);
        setGenre(genre);
        this.borrowed = false;
        this.borrowerName = null;
    }

    public String getAuthor() { return author; }
    public void setAuthor(String author) {
        if (author == null || author.trim().isEmpty()) {
            throw new IllegalArgumentException("Author cannot be empty");
        }
        this.author = author;
    }

    public String getGenre() { return genre; }
    public void setGenre(String genre) {
        this.genre = genre;
    }

    @Override
    public boolean borrow(String borrowerName) {
        if (borrowed) return false;
        this.borrowed = true;
        this.borrowerName = borrowerName;
        return true;
    }

    @Override
    public boolean returnItem() {
        if (!borrowed) return false;
        this.borrowed = false;
        this.borrowerName = null;
        return true;
    }

    @Override
    public boolean isBorrowed() {
        return borrowed;
    }

    @Override
    public String getBorrowerName() {
        return borrowerName;
    }

    @Override
    public String getDetails() {
        String status = borrowed ? "Borrowed by: " + borrowerName : "Available";
        return "Book: " + getTitle() + " by " + author + " (" + getYear() + ") — " + genre + " — " + status;
    }

    public String getStatus() {
        return borrowed ? "Borrowed" : "Available";
    }

    @Override
    public String toString() {
        return super.toString() + ", Author: " + author + ", Genre: " + genre + ", Status: " + getStatus();
    }
}
