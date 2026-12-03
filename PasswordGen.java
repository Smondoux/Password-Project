

public class PasswordGen {
    import java.security.SecureRandom;
    import java.util.Random;

    public Boolean goodPassword(String s) {
    if (s.length() < 8) {
        return false;
    }

    int upperCount = 0;
    int specialCount = 0;

    char[] specials = {'!', '@', '#', '$', '%', '^', '&', '*'};

    for (int i = 0; i < s.length(); i++) {

        if (Character.isUpperCase(s.charAt(i))) {
            upperCount++;
        }

        for (int k = 0; k < specials.length; k++) {
            if (s.charAt(i) == specials[k]) {
                specialCount++;
            }
        }
    }

    if (specialCount > 0 && upperCount > 0) {
        return true;
    }

    return false;
}
    
    public String generatePassword(){
    char[] letters = {
    'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J',
    'K', 'L', 'M', 'N', 'O', 'P', 'Q', 'R', 'S', 'T',
    'U', 'V', 'W', 'X', 'Y', 'Z',
    'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j',
    'k', 'l', 'm', 'n', 'o', 'p', 'q', 'r', 's', 't',
    'u', 'v', 'w', 'x', 'y', 'z', 
    '!', '@', '#', '$', '%', '^', '&', '*'
    };

    Random rand = new Random();

    String newPassword = "";
    for(int j = 0; j < 15; j++){
        int numLetter = rand.nextInt(2);
        if (numLetter == 0){
        newPassword += letters[rand.nextInt(60)];
        }
        else{
            newPassword += Integer.toString(rand.nextInt(9));
        }
    }

        if (goodPassword(newPassword) == true){
            return newPassword;
        }
        return generatePassword();
    }
}
