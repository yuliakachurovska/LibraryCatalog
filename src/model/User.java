package model;

import java.util.Scanner;

/**
 * Клас, що описує клієнта бібліотеки.
 */
public class User {
    private int id;
    private String name;
    private String contactInfo;
    private boolean isBlocked = false;

    public User() {}

    public User(int id, String name, String contactInfo, boolean isBlocked) {
        this.id = id;
        this.name = name;
        this.contactInfo = contactInfo;
        this.isBlocked = isBlocked;
    }

    public void inputData(Scanner scanner) {
        System.out.print("Enter User ID: ");
        this.id = scanner.nextInt();
        scanner.nextLine();
        System.out.print("Enter User Name: ");
        this.name = scanner.nextLine();
        this.isBlocked = false;
    }

    public String toCSV() {
        return id + "," + name + "," + contactInfo + "," + isBlocked;
    }


    public int getId() { return id; }
    public String getName() { return name; }

    public boolean isBlocked() {
        return isBlocked;
    }

    public void setBlocked(boolean blocked) {
        isBlocked = blocked;
    }

    @Override
    public String toString() {
        String status = isBlocked ? " (ЗАБЛОКОВАНО)" : "";
        return "User ID: " + id + " | Name: " + name + " | Contact: " + contactInfo + status;
    }
}