import java.math.BigInteger;
import java.security.SecureRandom;

public class RSA_Factorization_Test {

    private static final SecureRandom random = new SecureRandom();

    public static void main(String[] args) {
        // Lista rozmiarów kluczy do przetestowania
        int[] keySizes = {32, 40, 48, 56, 64, 72, 80, 88, 96, 128};

        // ZMIANA 1: Zaktualizowany nagłówek CSV (Czas_s)
        System.out.println("Bity;Metoda;Czas_s;Iteracje;CzySukces");

        for (int bits : keySizes) {
            runTest(bits);
        }
    }

    private static void runTest(int bits) {
        // 1. Generowanie n = p * q
        BigInteger p = BigInteger.probablePrime(bits / 2, random);
        BigInteger q = BigInteger.probablePrime(bits / 2, random);
        BigInteger n = p.multiply(q);

        // 2. Faktoryzacja (Łamanie)
        long startTime = System.nanoTime();

        // Używamy algorytmu Pollard's Rho
        BigInteger factor = pollardsRho(n);

        long endTime = System.nanoTime();

        // 3. Obliczenie czasu w SEKUNDACH
        double durationSeconds = (endTime - startTime) / 1_000_000_000.0;

        boolean success = factor.compareTo(BigInteger.ONE) > 0 && factor.compareTo(n) < 0;

        // Wypisanie danych w formacie CSV
        // ZMIANA 3: Formatowanie %.6f (6 miejsc po przecinku) dla lepszej precyzji przy małych czasach
        System.out.printf("%d;PollardRho;%.6f;%s;%s%n",
                bits,
                durationSeconds,
                "N/A",
                success ? "TAK" : "NIE");
    }

    private static BigInteger pollardsRho(BigInteger n) {
        if (n.compareTo(BigInteger.ONE) == 0) return BigInteger.ONE;
        if (n.isProbablePrime(20)) return n;

        BigInteger x = new BigInteger(n.bitLength(), random);
        BigInteger y = x;
        BigInteger c = new BigInteger(n.bitLength(), random);
        BigInteger d = BigInteger.ONE;

        while (d.compareTo(BigInteger.ONE) == 0) {
            // x = (x*x + c) % n
            x = x.multiply(x).add(c).mod(n);

            // y = (y*y + c) % n
            y = y.multiply(y).add(c).mod(n);
            y = y.multiply(y).add(c).mod(n);

            // d = gcd(|x - y|, n)
            d = x.subtract(y).abs().gcd(n);

            if (d.equals(n)) return pollardsRho(n);
        }
        return d;
    }
}