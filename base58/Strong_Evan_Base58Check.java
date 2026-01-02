package base58;
import java.math.BigInteger;
import java.util.Scanner;

public class Strong_Evan_Base58Check {
    private static final String BASE58_ALPHABET = "123456789ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz";

    public static String encodeBase58(String hex) {
        BigInteger x = new BigInteger(hex, 16);
        StringBuilder output = new StringBuilder();

        // Repeated division by 58
        while (x.compareTo(BigInteger.ZERO) > 0) {
            BigInteger[] divRem = x.divideAndRemainder(BigInteger.valueOf(58));
            x = divRem[0];
            int remainder = divRem[1].intValue();
            output.append(BASE58_ALPHABET.charAt(remainder));
        }

        // Count actual leading zeros in hex string
        for (int i = 0; i < hex.length() - 1 && hex.substring(i, i+2).equals("00"); i += 2) {
            output.append('1');
        }

        return output.reverse().toString();
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter hex string: ");
        String hexInput = scanner.nextLine().trim();
        String base58 = encodeBase58(hexInput);
        System.out.println("Base58Check = " + base58);
        scanner.close();
    }
}
