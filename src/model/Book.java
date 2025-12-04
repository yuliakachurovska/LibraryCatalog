package model;

import java.util.Scanner;

/**
 * Клас Книга. Розширює можливості Resource.
 * Додає автора та ISBN.
 */
public class Book extends Resource {
    private String author;
    private String isbn;

    public Book() {
        super();
    }

    public Book(String id, String title, double baseFee, boolean isRestricted, String author, String isbn) {
        super(id, title, baseFee, isRestricted);
        this.author = author;
        this.isbn = isbn;
    }

    @Override
    public void inputData(Scanner scanner) {
        super.inputData(scanner);

        scanner.nextLine(); // очистка
        System.out.print("Enter Author: ");
        this.author = scanner.nextLine();

        System.out.print("Enter ISBN: ");
        this.isbn = scanner.next();
    }

    @Override
    public String toCSV() {
        return "BOOK," + super.toCSV() + "," + author + "," + isbn;
    }

    @Override
    public String getType() {
        return "BOOK";
    }

    @Override
    public String toString() {
        return super.toString() + " | Author: " + author;
    }

    public String getAuthor() { return author; }
    public String getIsbn() { return isbn; }
}