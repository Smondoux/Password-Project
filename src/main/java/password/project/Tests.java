
package password.project;

public class Tests {
    public static void main(String[] args) {

        try {
            // Test password and passphrase generation
            PasswordGen gen = new PasswordGen();

            String password = gen.generatePassword(15);
            String passphrase = gen.generatePassphrase(5, '-');

            System.out.println(password);
            System.out.println(passphrase);
            // System.out.println(gen.generatePassphrase(0, '.'));

            // Hash the generated password
            char[] passwordChars = password.toCharArray();
            String stored = PasswordHash.hashPassword(passwordChars);

            // Save the hash to a local file
            PasswordStorage.savePassword("john", stored);

            PasswordStorage.savePassword("john", stored); // Attempt to save the same username again
            
            // Verify the password
            System.out.println("Correct password: " + PasswordHash.verifyPassword(passwordChars, stored));

            System.out.println("Incorrect password: " + PasswordHash.verifyPassword("wrongPassword".toCharArray(), stored));

            // Hash and save the passphrase
            String storedPassphrase = PasswordHash.hashPassword(passphrase.toCharArray());

            PasswordStorage.savePassword("john_passphrase", storedPassphrase);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
