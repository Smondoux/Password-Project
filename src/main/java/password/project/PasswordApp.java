package password.project;

import java.io.IOException;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;

@SpringBootApplication
@RestController
public class PasswordApp {
    public static void main(String[] args) {
        SpringApplication.run(PasswordApp.class, args);
    }

    @GetMapping(value = "/password")
    public String generatePassword(
    @RequestParam(name = "passwordLength", defaultValue = "15") int passwordLength
    ) {
        try {
            return new PasswordGen().generatePassword(passwordLength);
        } catch (Exception e) {
            return e.toString();
        }
    }

    @GetMapping(value = "/passphrase")
    public String generatePassphrase(
    // URL search parameters
    @RequestParam(name = "wordCount", defaultValue = "5") int wordCount,
    @RequestParam(name = "concatenator", defaultValue = "-") char concatenator
    ) {
        try {
            return new PasswordGen().generatePassphrase(wordCount, concatenator);
        } catch (Exception e) {
            return e.toString();
        }
    }
}