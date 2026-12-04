
package password.project;

import java.util.Arrays;
import java.util.Base64;

public class Tests {

    public static void main(String[] args) {

        try {
            //Test password generation
            PasswordGen gen = new PasswordGen();

            String password = gen.generatePassword();
            String passphrase = gen.generatePassphrase(5, '-');

            System.out.println("===== PASSWORD GENERATION =====");
            System.out.println("Generated password: " + password);
            System.out.println("Generated passphrase: " + passphrase);


            //Test salt generation
            System.out.println("\n===== SALT GENERATION =====");

            byte[] salt1 = PasswordHash.getSalt();
            byte[] salt2 = PasswordHash.getSalt();

            System.out.println("Salt 1: " +
                Base64.getEncoder().encodeToString(salt1));

            System.out.println("Salt 2: " +
                Base64.getEncoder().encodeToString(salt2));

            System.out.println("Salt length: " + salt1.length + " bytes");

            System.out.println("Are salts identical? " +
                Arrays.equals(salt1, salt2));


            //Hash the generated password
            System.out.println("\n===== PASSWORD HASHING =====");

            char[] passwordChars = password.toCharArray();

            String stored = PasswordHash.hashPassword(passwordChars);

            System.out.println("Stored password hash: " + stored);


            //Save password hash to local file
            PasswordStorage.savePassword("john", stored);

            System.out.println("Password hash saved to file!");


            //Extract and display the salt stored with the hash
            String[] parts = stored.split(":");

            int iterations = Integer.parseInt(parts[0]);

            String storedSalt = parts[1];

            System.out.println("Iterations: " + iterations);
            System.out.println("Salt stored with password: " + storedSalt);


            //Verify the original password
            System.out.println("\n===== PASSWORD VERIFICATION =====");

            boolean correctPassword =
                PasswordHash.verifyPassword(passwordChars, stored);

            System.out.println("Correct password accepted: " +
                correctPassword);


            //Verify an incorrect password
            boolean incorrectPassword =
                PasswordHash.verifyPassword(
                    "WrongPassword123!".toCharArray(), stored);

            System.out.println("Incorrect password rejected: " +
                !incorrectPassword);


            //Test the generated passphrase with hashing too
            System.out.println("\n===== PASSPHRASE HASHING =====");

            char[] passphraseChars = passphrase.toCharArray();

            String storedPassphrase =
                PasswordHash.hashPassword(passphraseChars);

            System.out.println("Passphrase hash: " + storedPassphrase);

            System.out.println("Passphrase verification: " +
                PasswordHash.verifyPassword(
                    passphraseChars, storedPassphrase));


            //Save passphrase hash to local file
            PasswordStorage.savePassword("john_passphrase", storedPassphrase);

            System.out.println("Passphrase hash saved to file!");


            //Clear password character arrays
            Arrays.fill(passwordChars, '\0');
            Arrays.fill(passphraseChars, '\0');

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
