package com.library.model;

public interface Borrowable {
    boolean borrow(String borrowerName);
    boolean returnItem();
    boolean isBorrowed();
    String getBorrowerName();
}
