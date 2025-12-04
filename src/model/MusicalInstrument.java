package model;

import java.util.Scanner;

/**
 * Клас Музичний Інструмент. Додає виробника, тип та серійний номер.
 */
public class MusicalInstrument extends Resource {
    private String manufacturer;
    private String instrumentType; // наприклад, Guitar, Drum Kit, Keyboard
    private String serialNumber;

    public MusicalInstrument() { super(); }

    public MusicalInstrument(String id, String title, double baseFee, boolean isRestricted, String manufacturer, String instrumentType, String serialNumber) {
        super(id, title, baseFee, isRestricted);
        this.manufacturer = manufacturer;
        this.instrumentType = instrumentType;
        this.serialNumber = serialNumber;
    }

    @Override
    public void inputData(Scanner scanner) {
        super.inputData(scanner);
        scanner.nextLine();
        System.out.print("Enter Manufacturer: ");
        this.manufacturer = scanner.nextLine();
        System.out.print("Enter Instrument Type (e.g. Guitar): ");
        this.instrumentType = scanner.nextLine();
        System.out.print("Enter Serial Number: ");
        this.serialNumber = scanner.nextLine();
    }

    @Override
    public String toCSV() {
        return "INSTRUMENT," + super.toCSV() + "," + manufacturer + "," + instrumentType + "," + serialNumber;
    }

    @Override
    public String getType() {
        return "INSTRUMENT";
    }

    @Override
    public String toString() {
        return super.toString() + " | Type: " + instrumentType + " | Manuf.: " + manufacturer;
    }

    // Геттери (для XML)
    public String getManufacturer() { return manufacturer; }
    public String getInstrumentType() { return instrumentType; }
    public String getSerialNumber() { return serialNumber; }
}