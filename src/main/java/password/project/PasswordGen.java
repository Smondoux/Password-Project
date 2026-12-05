package password.project;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.HashMap;

public class PasswordGen {
    // Our secure random number generator object
    SecureRandom rand = new SecureRandom();
    
    Path wordlistPath = Path.of("eff_large_wordlist.txt");

    HashMap<String, String> wordMap = new HashMap<>();
    public PasswordGen() throws IOException {
        // Iterate over all lines of wordlist, save them to hash map as diceCode -> word
        for (String line : Files.readAllLines(wordlistPath)) {
            String[] parts = line.split("\\s+"); // Split on one or more whitespace characters
            wordMap.put(parts[0], parts[1]);
        }
    }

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
        if (length < 10) {
            throw new IllegalArgumentException("Your password turned into a black hole.");
        } else if (length > 100000) {
            throw new IllegalArgumentException("Uhh... we only have so much compute.");
        }

        char[] letters = {
                'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J',
                'K', 'L', 'M', 'N', 'O', 'P', 'Q', 'R', 'S', 'T',
                'U', 'V', 'W', 'X', 'Y', 'Z',
                'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j',
                'k', 'l', 'm', 'n', 'o', 'p', 'q', 'r', 's', 't',
                'u', 'v', 'w', 'x', 'y', 'z',
                '!', '@', '#', '$', '%', '^', '&', '*',
                '0', '1', '2', '3', '4', '5', '6', '7', '8', '9'
        };
    
        String newPassword = "";
        for (int j = 0; j < length; j++) {
            newPassword += letters[rand.nextInt(letters.length)];
        }

        if (strongPassword(newPassword)) {
            return newPassword;
        }
        return generatePassword(length); // Fallback
    }

    // Generate wordCount random words, separated by our concatenator
    // TODO: Maybe refactor to a StringBuilder?
    public String generatePassphrase(int wordCount, char concatenator) {
        if (wordCount < 1) {
            throw new IllegalArgumentException("Give me a passphrase with NOTHIN'");
        } else if (wordCount > 1000) {
            throw new IllegalArgumentException("Unfortunately, our infinite monkeys have run out of typewriter paper.");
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
        if (diceCodes.length < 1 || diceCodes.length > 1000) {
            throw new IllegalArgumentException("diceCodes must be at least 1 and at most 1000.");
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
            throw new IllegalArgumentException("Word count must be at least 1.");
        } else if (wordCount > 1000) {
            throw new IllegalArgumentException("What kind of password are you trying to generate here?");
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
        if (input.length() < 1) {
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