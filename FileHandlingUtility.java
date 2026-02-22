import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

/**
 * FileHandlingUtility
 * Demonstrates basic text file operations: Read, Write, and Modify (Append).
 */
public class FileHandlingUtility {

    public static void main(String[] args) {
        String fileName = "sample.txt";

        System.out.println("--- 1. Writing to File ---");
        writeToFile(fileName, "Hello, this is the initial content.\n");

        System.out.println("\n--- 2. Reading from File ---");
        readFromFile(fileName);

        System.out.println("\n--- 3. Modifying (Appending) File ---");
        modifyFile(fileName, "This is newly appended text.\n");

        System.out.println("\n--- 4. Reading Modified File ---");
        readFromFile(fileName);
    }

    /**
     * Writes content to a file. Overwrites if it already exists.
     */
    public static void writeToFile(String fileName, String content) {
        try {
            FileWriter writer = new FileWriter(fileName);
            writer.write(content);
            writer.close();
            System.out.println("Successfully wrote to '" + fileName + "'.");
        } catch (IOException e) {
            System.out.println("An error occurred while writing.");
            e.printStackTrace();
        }
    }

    /**
     * Reads content from a file and prints it to the console.
     */
    public static void readFromFile(String fileName) {
        try {
            File file = new File(fileName);
            Scanner scanner = new Scanner(file);
            while (scanner.hasNextLine()) {
                String data = scanner.nextLine();
                System.out.println(data);
            }
            scanner.close();
        } catch (FileNotFoundException e) {
            System.out.println("An error occurred while reading. File not found.");
            e.printStackTrace();
        }
    }

    /**
     * Appends content to an existing file.
     */
    public static void modifyFile(String fileName, String additionalContent) {
        try {
            // Setting the second parameter to 'true' enables append mode.
            FileWriter writer = new FileWriter(fileName, true);
            writer.write(additionalContent);
            writer.close();
            System.out.println("Successfully modified (appended to) '" + fileName + "'.");
        } catch (IOException e) {
            System.out.println("An error occurred while modifying.");
            e.printStackTrace();
        }
    }
}
