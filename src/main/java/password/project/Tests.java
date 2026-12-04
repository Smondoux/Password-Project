package password.project;

// TODO: DELETE
public class Tests {
    public static void main(String[] args) {
        try {
            PasswordGen gen = new PasswordGen();

            System.out.println(gen.generatePassword(15));
            System.out.println(gen.generatePassphrase(5, '-'));
            System.out.println(gen.generatePassphrase(0, '.'));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}