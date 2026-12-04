
package password.project;

import java.util.Arrays;
import java.util.Base64;

public class Tests {

    public static void main(String[] args) {

        try {
            //Test password generation
            PasswordGen gen = new PasswordGen();

            System.out.println(gen.generatePassword(15));
            System.out.println(gen.generatePassphrase(5, '-'));
            System.out.println(gen.generatePassphrase(0, '.'));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
