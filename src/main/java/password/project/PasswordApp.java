package password.project;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;

@SpringBootApplication
@RestController
public class PasswordApp {
    public static void main(String[] args) {
        SpringApplication.run(PasswordApp.class, args);
    }

    @GetMapping(value = "/password")
    public ResponseEntity<String> generatePassword(
        @RequestParam(name = "passwordLength", defaultValue = "16") int passwordLength,
        @RequestParam(name = "minNumbers", defaultValue = "1") int minNumbers,
        @RequestParam(name = "minSpecial", defaultValue = "1") int minSpecial
    ) {
        try {
            return ResponseEntity.ok(new PasswordGen().generatePassword(passwordLength, minNumbers, minSpecial));
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("The server may be on fire. Try again?");
        }
    }

    @GetMapping(value = "/passphrase")
    public ResponseEntity<String> generatePassphrase(
        // URL search parameters
        @RequestParam(name = "wordCount", defaultValue = "5") int wordCount,
        @RequestParam(name = "concatenator", defaultValue = "-") char concatenator
    ) {
        try {
            return ResponseEntity.ok(new PasswordGen().generatePassphrase(wordCount, concatenator));
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("No passphrase for you. This is one is my bad.");
        }
    }

    @GetMapping(value = "/dice-word")
    public ResponseEntity<String> diceWord(
        @RequestParam(name = "diceCode") String diceCode
    ) {
        try {
            if (!diceCode.matches("[1-6]{5}")) {
                throw new IllegalArgumentException("Dice code must be five numbers between 1 and 6, inclusive.");
            }

            return ResponseEntity.ok(new PasswordGen().codeToWord(diceCode));
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Error finding word from dice code.");
        }
    }

    @PostMapping(value = "/registration")
    public ResponseEntity<String> register(
        @RequestParam(name = "username") String username,
        @RequestParam(name = "password") String password
    ) {
        if (username.isBlank() || password.isEmpty()) {
            return ResponseEntity.badRequest().body("Username and password must be entered.");
        }

        try {
            if (!PasswordGen.strongPassword(password, 0, 0, 16)) {
                throw new IllegalArgumentException("Password must be at least 16 characters long.");
            }

            String hash = PasswordHash.hashPassword(password);
            PasswordStorage.savePassword(username, hash);

            return ResponseEntity.ok("Credentials saved successfully.");
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("An error occurred during registration. Please try again.");
        }
    }

    @PostMapping(value = "/login")
    public ResponseEntity<String> login(
        @RequestParam(name = "username") String username,
        @RequestParam(name = "password") String password
    ) {
        if (username.isBlank() || password.isEmpty()) {
            return ResponseEntity.badRequest().body("Username and password must be entered.");
        }

        try {
            String storedHash = PasswordStorage.findPasswordHash(username);

            if (storedHash == null ||
                !PasswordHash.verifyPassword(password.toCharArray(), storedHash)) {
                return ResponseEntity.badRequest().body("Invalid username or password.");
            }

            return ResponseEntity.ok("Welcome, " +username+ "!");
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("An error occurred during login. Please try again.");
        }
    }
}
