/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package library;

/**
 *
 * @author saed moftah
 */
public class Book extends LibraryItem implements Borrowable {

    
@Override
public void borrowBook() {

    if (available) {
        available = false;
        System.out.println("Book borrowed successfully!");
    } else {
        System.out.println("Book is not available!");
    }
}

@Override
public void returnBook() {

    available = true;

    System.out.println("Book returned successfully!");
}

    
    private String author;
    private boolean available;

    public Book(int itemId, String title,
                String author) {

        super(itemId, title);

        this.author = author;
        this.available = true;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public void displayDetails() {

        System.out.println("Book ID: " + itemId);
        System.out.println("Title: " + title);
        System.out.println("Author: " + author);
        System.out.println("Available: " + available);
    }
}
