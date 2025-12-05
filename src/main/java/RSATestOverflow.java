import java.math.BigInteger;
import java.security.SecureRandom;

public class RSATestOverflow {

    public static void main(String[] args) {
        // 1. Generujemy małe klucze dla czytelności wyników
        // (W normalnym RSA liczby są gigantyczne, tu zrobimy mniejsze, żebyś widział co się dzieje)
        int bitLength = 768;
        SecureRandom random = new SecureRandom();

        BigInteger p = BigInteger.probablePrime(bitLength / 2, random);
        BigInteger q = BigInteger.probablePrime(bitLength / 2, random);

        BigInteger n = p.multiply(q);

        BigInteger phi = (p.subtract(BigInteger.ONE)).multiply(q.subtract(BigInteger.ONE));
        BigInteger e = new BigInteger("65537");
        BigInteger d = e.modInverse(phi);

        System.out.println("--- EKSPERYMENT: m >= n ---");
        System.out.println("Wartość n (moduł): " + n);

        // 2. Tworzymy liczbę m, która jest WIĘKSZA od n
        // Najprostszy przykład: m = n + 123
        BigInteger mOriginal = n.add(new BigInteger("123"));

        System.out.println("Oryginalne m (m >= n): " + mOriginal);
        System.out.println("Czy m jest większe od n ? ->  " + (mOriginal.compareTo(n) > 0));

        // 3. Szyfrowanie: c = m^e mod n
        BigInteger c = mOriginal.modPow(e, n);
        System.out.println("Szyfrogram c: " + c);

        // 4. Odszyfrowanie: m_decrypted = c^d mod n
        BigInteger mDecrypted = c.modPow(d, n);
        System.out.println("Odszyfrowane m -> " + mDecrypted);

        // 5. Sprawdzenie
        if (mOriginal.equals(mDecrypted)) {
            System.out.println("\nWNIOSEK: Udało się! (To się nie powinno zdarzyć)");
        } else {
            System.out.println("\n Odszyfrowana wiadomość jest inna niż oryginał.");
            System.out.println("Zauważ, że odszyfrowana liczba to reszta z dzielenia: " + mOriginal.mod(n));
        }
    }
}