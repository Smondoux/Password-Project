package password.project;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.HashMap;
public class PasswordGen {
    // Our secure random number generator object
    static SecureRandom rand = new SecureRandom();
    
    Path wordlistPath = Path.of("eff_large_wordlist.txt");

    HashMap<String, String> wordMap = new HashMap<>();
    public PasswordGen() throws IOException {
        // Iterate over all lines of wordlist, save them to hash map as diceCode -> word
        for (String line : Files.readAllLines(wordlistPath)) {
            String[] parts = line.split("\\s+"); // Split on one or more whitespace characters
            wordMap.put(parts[0], parts[1]);
        }
    }

    public static Boolean strongPassword(String s) {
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
                    break; // It is special, we can stop iterating
                }
            }
        }

        // Ensure we have at least 1 special and 1 uppercase character
        if (specialCount > 0 && upperCount > 0) {
            return true;
        }

        return false;
    }

    public String generatePassword(int length) {
        char[] letters = {
                'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J',
                'K', 'L', 'M', 'N', 'O', 'P', 'Q', 'R', 'S', 'T',
                'U', 'V', 'W', 'X', 'Y', 'Z',
                'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j',
                'k', 'l', 'm', 'n', 'o', 'p', 'q', 'r', 's', 't',
                'u', 'v', 'w', 'x', 'y', 'z',
                '!', '@', '#', '$', '%', '^', '&', '*'
        };
    
        String newPassword = "";

        for (int j = 0; j < length; j++) {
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
        return generatePassword(length);
    }

    // Generate wordCount random words, separated by our concatenator
    // TODO: Maybe refactor to a StringBuilder?
    public String generatePassphrase(int wordCount, char concatenator) {
        // Enforce min/max passphrase length, 5/20 respectively
        if (wordCount < 5) {
            return generatePassphrase(5, concatenator);
        } else if (wordCount > 20) {
            return generatePassphrase(20, concatenator);
        }

        String[] words = codesToWords(wordCount);
        String passphrase = "";
        
        // Concatenate each word in the passphrase
        for (int i = 0; i < words.length; i++) {
            if (i != 0) {
                passphrase += concatenator;
            }
            passphrase += words[i];
        }

        return passphrase;
    }

    public String codeToWord(String diceCode) {
        char[] diceValues = {'1', '2', '3', '4', '5', '6'};

        // Empty diceCode -> generate a random code
        if (diceCode.equals("")) {
            diceCode = "";
            // Generate a new diceCode from 5 numbers between 1-6, inclusive
            for (int i = 0; i < 5; i++) {
                diceCode += rand.nextInt(6) + 1; 
            }
        } else if (diceCode.length() != 5 || !validateString(diceCode, diceValues)) {
            throw new IllegalArgumentException("diceCode must consist of 5 integers 1-6, inclusive.");
        }

        return wordMap.get(diceCode);
    }

    // Return an array of words from an array of dice codes
    // Codes may be empty, since it calls codeToWord() for each word
    public String[] codesToWords(String[] diceCodes) {
        if (diceCodes.length < 1) {
            throw new IllegalArgumentException("diceCodes must be non-empty.");
        }

        String[] words = new String[diceCodes.length];

        for (int i = 0; i < diceCodes.length; i++) {
            words[i] = codeToWord(diceCodes[i]);
        }

        return words;
    }

    // Overloaded constructor. Returns a String[] of wordCount random words
    public String[] codesToWords(int wordCount) {
        if (wordCount < 1) {
            throw new IllegalArgumentException("wordCount must be at least 1.");
        }

        String[] words = new String[wordCount]; 

        for (int i = 0; i < wordCount; i++) {
            words[i] = codeToWord("");
        }

        return words;
    }

    // Ensure all characters of input are in allowedValues
    // true == valid string, else false
    public boolean validateString(String input, char[] allowedChars) {
        // Disallow empty strings
        if (input.length() > 1) {
            return false;
        }

        boolean charFound;

        // Loop over all characters of the input string
        for (int i = 0; i < input.length(); i++) {
            charFound = false;

            // Is the character we are looking at in the list of allowedChars?
            for (int j = 0; j < allowedChars.length; j++) {
                if (input.charAt(i) == allowedChars[j]) {   
                    charFound = true;
                    break;
                }
            }

            // We have looked at all allowedChars; did the character match one?
            // If not, this string must not be valid
            if (charFound == false) {
                return false;
            }
        }

        return true;
    }
}