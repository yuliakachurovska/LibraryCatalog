package model;

import java.util.Scanner;

/**
 * Клас Платівка. Додає виконавця, жанр та формат.
 */
public class Record extends Resource {
    private String artist;
    private String genre;
    private String format; // Vinyl, CD, Digital

    public Record() { super(); }

    public Record(String id, String title, double baseFee, boolean isRestricted, String artist, String genre, String format) {
        super(id, title, baseFee, isRestricted);
        this.artist = artist;
        this.genre = genre;
        this.format = format;
    }

    @Override
    public void inputData(Scanner scanner) {
        super.inputData(scanner);
        scanner.nextLine();
        System.out.print("Enter Artist/Band: ");
        this.artist = scanner.nextLine();
        System.out.print("Enter Genre: ");
        this.genre = scanner.nextLine();
        System.out.print("Enter Format (Vinyl/CD): ");
        this.format = scanner.nextLine();
    }

    @Override
    public String toCSV() {
        return "RECORD," + super.toCSV() + "," + artist + "," + genre + "," + format;
    }

    @Override
    public String getType() {
        return "RECORD";
    }

    @Override
    public String toString() {
        return super.toString() + " | Artist: " + artist + " | Genre: " + genre;
    }

    // Геттери (для XML)
    public String getArtist() { return artist; }
    public String getGenre() { return genre; }
    public String getFormat() { return format; }
}