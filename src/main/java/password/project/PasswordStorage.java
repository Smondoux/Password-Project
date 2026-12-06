
package password.project;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.charset.StandardCharsets;

public class PasswordStorage {
    // Location of the file where password records will be stored
    private static final Path FILE = Path.of("passwords.txt");

    // Saves a username and its corresponding password hash
    public static void savePassword(String username, String storedHash) throws IOException {
        if (username == null || !username.matches("[A-Za-z0-9_-]{3,32}")) {
            throw new IllegalArgumentException("Username must between 3-32 characters long and contain only letters, numbers, underscores, or hyphens.");
        }

        // Check whether the username already exists
        if (Files.exists(FILE)) {

            for (String line : Files.readAllLines(FILE)) {

                String[] parts = line.split(":", 2);

                if (parts[0].toLowerCase().equals(username.toLowerCase())) {
                    throw new IllegalArgumentException("Username already exists!");
                }
            }
        }
        
        // Prevent usernames from creating additional records
        if (username.contains(":") || username.contains("\n") || username.contains("\r")) {
            throw new IllegalArgumentException("Invalid username.");
        }

        // Combine the username and hash into one record
        String record = username + ":" + storedHash + System.lineSeparator();

        // Write the record to the file
        // CREATE creates the file if it does not exist
        // APPEND adds the record without overwriting existing records
        Files.writeString(
            FILE,
            record,
            StandardCharsets.UTF_8,
            StandardOpenOption.CREATE,
            StandardOpenOption.APPEND
        );
    }

    public static String findPasswordHash(String username) throws IOException {
        if (!Files.exists(FILE)) {
            return null;
        }

        for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
            String[] parts = line.split(":", 2);

            if (parts[0].toLowerCase().equals(username.toLowerCase())) {
                return parts[1];
            }
        }

        return null;
    }
}
