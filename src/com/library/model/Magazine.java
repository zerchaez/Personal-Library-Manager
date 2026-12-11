package com.library.model;

public class Magazine extends LibraryItem {
    private int issueNumber;

    public Magazine(String title, int year, int issueNumber) {
        super(title, year);
        setIssueNumber(issueNumber);
    }

    public int getIssueNumber() { return issueNumber; }
    public void setIssueNumber(int issueNumber) {
        if (issueNumber <= 0) {
            throw new IllegalArgumentException("Issue number must be positive");
        }
        this.issueNumber = issueNumber;
    }

    @Override
    public String getDetails() {
        return "Magazine: " + getTitle() + ", Issue #" + issueNumber + " (" + getYear() + ")";
    }

    @Override
    public String toString() {
        return super.toString() + ", Issue: " + issueNumber;
    }
}
