package model;

import java.util.Scanner;

/**
 * Абстрактний базовий клас, що описує загальний ресурс бібліотеки.
 * Містить загальні поля: ID, назва, ціна, доступність.
 */
public abstract class Resource {
    private String id;
    private String title;
    private double baseFee; // Ціна за добу
    private boolean isRestricted;

    public Resource() {
    }

    public Resource(String id, String title, double baseFee, boolean isRestricted) {
        this.id = id;
        this.title = title;
        this.baseFee = baseFee;
        this.isRestricted = isRestricted;
    }


    /**
     * Зчитує загальні дані ресурсу з переданого сканера.
     * @param scanner сканер (консоль або файл)
     */
    public void inputData(Scanner scanner) {

        System.out.print("Enter ID: ");
        this.id = scanner.next();
        scanner.nextLine();

        System.out.print("Enter Title: ");
        this.title = scanner.nextLine();

        System.out.print("Enter Daily Fee: ");
        if (scanner.hasNextDouble()) {
            this.baseFee = scanner.nextDouble();
        }
        scanner.nextLine();

        System.out.print("Is Restricted (true/false): ");
        this.isRestricted = scanner.nextBoolean();
    }

    /**
     * Записує дані ресурсу у рядок (для CSV файлу або консолі).
     * @return рядок у форматі CSV
     */
    public String toCSV() {
        return id + "," + title + "," + baseFee + "," + isRestricted;
    }


    public String getId() { return id; }
    public String getTitle() { return title; }
    public double getBaseFee() { return baseFee; }
    public boolean isRestricted() { return isRestricted; }

    @Override
    public String toString() {
        return "ID: " + id + " | \"" + title + "\" | Fee: " + baseFee;
    }

    public abstract String getType();
}