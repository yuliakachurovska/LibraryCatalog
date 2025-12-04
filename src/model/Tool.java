package model;

import java.util.Scanner;

/**
 * Клас Інструмент. Додає бренд та стан інструменту.
 */
public class Tool extends Resource {
    public String brand;
    public String condition; // наприклад "New", "Worn", "Broken"

    public Tool() { super(); }

    public Tool(String id, String title, double baseFee, boolean isRestricted, String brand, String condition) {
        super(id, title, baseFee, isRestricted);
        this.brand = brand;
        this.condition = condition;
    }

    @Override
    public void inputData(Scanner scanner) {
        super.inputData(scanner);
        scanner.nextLine();
        System.out.print("Enter Brand: ");
        this.brand = scanner.nextLine();
        System.out.print("Enter Condition: ");
        this.condition = scanner.nextLine();
    }

    @Override
    public String toCSV() {
        // Перше слово TOOL маркує тип для парсера
        return "TOOL," + super.toCSV() + "," + brand + "," + condition;
    }

    @Override
    public String getType() {
        return "TOOL";
    }

    public String getBrand() {
        return brand;
    }

    public String getCondition() {
        return condition;
    }
}