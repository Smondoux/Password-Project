package password.project;

//https://mojoauth.com/security-guides/pbkdf2-in-java

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Base64;
import java.security.SecureRandom; //'provides cryptographically strong RNG'
//http://docs.oracle.com/javase/8/docs/api/java/security/SecureRandom.html

//Implementing the PBKDF2 Algorithm implementation (PBKDF2 - Password-Based Key Derivation Function 2.)
//https://pages.nist.gov/800-63-4/sp800-63b.html#abstract
//https://nvlpubs.nist.gov/nistpubs/Legacy/SP/nistspecialpublication800-132.pdf
public class PasswordHash {
    //https://docs.oracle.com/javase/8/docs/api/java/security/SecureRandom.html
    private static final SecureRandom random = new SecureRandom(); //creates generator to use as we get salt

    public static byte[] getSalt() {
        byte[] salt = new byte[16]; //16 bytes = 128 bits
        random.nextBytes(salt);
        return salt;
    }
    //takes the password, salt, and number of iterations to derive a key using PBKDF2 with HMAC SHA256 
    //Runs the pseudo-random function (PRF) on the password and salt for the specified number of iterations to produce a derived key of the specified length.
    public static byte[] deriveKey(char[] password, byte[] salt, int iterations) throws Exception{
        PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, 256); //256 bits
        try{
            SecretKeyFactory key = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256"); //Uses Java's built in PBKDF2 implementation with HMAC SHA256
            //HMAC - HAsh-based Message Authentication Code - https://en.wikipedia.org/wiki/HMAC
            return key.generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword(); //clear password from memory
        }
    }

    public static String hashPassword(char[] password) throws Exception {
        byte[] salt = getSalt(); //get salt
        System.out.println(Base64.getEncoder().withoutPadding().encodeToString(salt));
        byte[] derivedKey = deriveKey(password, salt, 600000); //derive key with 600,000 iterations, the recommended by OWASP (Open Worldwide Application Security Project) //256 bit key
        Base64.Encoder encoder = Base64.getEncoder().withoutPadding(); //encode the derived key to base64, takes bytes and converts them to string to be stored
        return 600_000 + ":" + encoder.encodeToString(salt) + ":" + encoder.encodeToString(derivedKey); //return the iterations, salt, and derived key as a string
        //format: iterations:salt:derivedKey
    }

    // Overloaded constructor, takes String
    public static String hashPassword(String password) throws Exception {
        return hashPassword(password.toCharArray());
    }

    public static boolean verifyPassword(char[] password, String stored) throws Exception {
        String[] parts = stored.split(":"); //split the stored string into parts
        int iterations = Integer.parseInt(parts[0]); //get the iterations
        byte[] salt = Base64.getDecoder().decode(parts[1]); //get the salt
        byte[] derivedKey = Base64.getDecoder().decode(parts[2]); //get the derived key

        byte[] newDerivedKey = deriveKey(password, salt, iterations); //derive a new key with the same salt and iterations

        return MessageDigest.isEqual(derivedKey, newDerivedKey); //compare the derived keys using MessageDigest.isEqual to prevent timing attacks
    }
}
