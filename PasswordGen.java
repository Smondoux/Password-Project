import java.security.SecureRandom;

public class PasswordGen {
    public Boolean strongPassword(String s) {
        if (s.length() < 8) {
            return false;
        }

        int upperCount = 0;
        int specialCount = 0;

        char[] specials = { '!', '@', '#', '$', '%', '^', '&', '*' };
        for (int i = 0; i < s.length(); i++) {
            // Count uppercase characters
            if (Character.isUpperCase(s.charAt(i))) {
                upperCount++;
                continue; // It is uppercase, go next
            }

            // Character is not uppercase; is it a special character?
            for (int k = 0; k < specials.length; k++) {
                if (s.charAt(i) == specials[k]) {
                    specialCount++;
                    break; // It is special, no need to iterate
                }
            }
        }

        if (specialCount > 0 && upperCount > 0) {
            return true;
        }

        return false;
    }

    public String generatePassword() {
        char[] letters = {
                'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J',
                'K', 'L', 'M', 'N', 'O', 'P', 'Q', 'R', 'S', 'T',
                'U', 'V', 'W', 'X', 'Y', 'Z',
                'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j',
                'k', 'l', 'm', 'n', 'o', 'p', 'q', 'r', 's', 't',
                'u', 'v', 'w', 'x', 'y', 'z',
                '!', '@', '#', '$', '%', '^', '&', '*'
        };

        SecureRandom rand = new SecureRandom();
        String newPassword = "";

        for (int j = 0; j < 15; j++) {
            int numLetter = rand.nextInt(2);

            if (numLetter == 0) {
                newPassword += letters[rand.nextInt(60)];
            } else {
                // Bound is exclusive. rand.nextInt(10) will correctly give us 0-9
                newPassword += Integer.toString(rand.nextInt(10));
            }
        }

        if (strongPassword(newPassword)) {
            return newPassword;
        }
        return generatePassword();
    }
}
