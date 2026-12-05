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
    @RequestParam(name = "passwordLength", defaultValue = "16") int passwordLength
    ) {
        try {
            return ResponseEntity.ok(new PasswordGen().generatePassword(passwordLength));
        } catch (IllegalArgumentException e) {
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
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("No passphrase for you. This is one is my bad.");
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
            // TODO: Connect this
            throw new Exception("Registration is not implemented yet.");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(e.getMessage());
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
            // TODO: Connect this
            throw new Exception("Login is not implemented yet.");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }
}