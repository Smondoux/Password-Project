public class Tests {
    public static void main(String[] args) {
        try {
            PasswordGen gen = new PasswordGen();

            System.out.println(gen.generatePassword());
            System.out.println(gen.generatePassphrase(5, '-'));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}