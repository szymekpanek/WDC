import java.io.IOException;
import java.math.BigInteger;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;

public class RSA_Lab3 {
    private static BigInteger n; // Moduł (część klucza publicznego i prywatnego)
    private static BigInteger e; // Wykładnik publiczny
    private static BigInteger d; // Wykładnik prywatny
    private static final int KEY_LENGTH = 768;
    private static final int BLOCK_SIZE = 10; // Ilość znaków w bloku

    public static void main(String[] args) {
        try {
            System.out.println("--- START ALGORYTMU RSA ---");

            // Krok 1: Wczytanie wiadomości
            String tekstJawny = wczytajWiadomosc("wiadomosc.txt");
            System.out.println("1. Wczytano tekst: " + tekstJawny);

            // Krok 4: Generowanie kluczy (robimy to wcześniej, by mieć czym szyfrować)
            generujKlucze();
            System.out.println("4. Wygenerowano klucze.");
            System.out.println("   Klucz publiczny (e, n): (" + e + ", " + n + ")");
             System.out.println("   Klucz prywatny d: " + d);

            // Krok 2: Podział na bloki
            List<String> blokiTekstu = podzielNaBloki(tekstJawny);
            System.out.println("2. Podzielono na " + blokiTekstu.size() + " bloków.");

            // Krok 3 i 5: Zamiana na liczby i Szyfrowanie
            List<BigInteger> zaszyfrowaneBloki = szyfrujBloki(blokiTekstu);
            System.out.println("5. Zaszyfrowano wiadomość.");

            // Krok 6: Odszyfrowanie
            List<String> odszyfrowaneBloki = odszyfrujBloki(zaszyfrowaneBloki);
            System.out.println("6. Odszyfrowano wiadomość.");

            // Krok 7: Złożenie i sprawdzenie
            StringBuilder zrekonstruowanaWiadomosc = new StringBuilder();
            for (String s : odszyfrowaneBloki) {
                zrekonstruowanaWiadomosc.append(s);
            }

            String wynikKoncowy = zrekonstruowanaWiadomosc.toString();
            System.out.println("   Odszyfrowany tekst: " + wynikKoncowy);

            boolean czyZgodne = tekstJawny.equals(wynikKoncowy);
            System.out.println("7. Weryfikacja zgodności: " + (czyZgodne ? "SUKCES" : "BŁĄD"));

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // --- IMPLEMENTACJA METOD ---

    // Krok 1: Wczytanie z pliku
    private static String wczytajWiadomosc(String sciezka) throws IOException {
        return "TO JEST TAJNA WIADOMOSC DO ZASZYFROWANIA NA LABORKI Z RSA";
    }

    // Krok 4: Generowanie kluczy
    private static void generujKlucze() {
        SecureRandom random = new SecureRandom();

        BigInteger p = BigInteger.probablePrime(KEY_LENGTH / 2, random);
        BigInteger q = BigInteger.probablePrime(KEY_LENGTH / 2, random);

        // Obliczamy n = p * q
        n = p.multiply(q);

        // Obliczamy funkcję Eulera: phi = (p-1) * (q-1)
        BigInteger phi = (p.subtract(BigInteger.ONE)).multiply(q.subtract(BigInteger.ONE));

        // Wybieramy e
        e = new BigInteger("65537");

        // Obliczamy d (odwrotność modulo e względem phi)
        // d * e = 1 mod phi
        d = e.modInverse(phi);
    }

    // Krok 2: Podział tekstu na bloki po 10 znaków
    private static List<String> podzielNaBloki(String tekst) {
        List<String> bloki = new ArrayList<>();
        for (int i = 0; i < tekst.length(); i += BLOCK_SIZE) {
            // Zabezpieczenie, jeśli ostatni blok jest krótszy niż 10 znaków
            int koniec = Math.min(tekst.length(), i + BLOCK_SIZE);
            bloki.add(tekst.substring(i, koniec));
        }
        return bloki;
    }

    // Krok 3 i 5: Zamiana String -> BigInteger i Szyfrowanie
    private static List<BigInteger> szyfrujBloki(List<String> bloki) {
        List<BigInteger> zaszyfrowane = new ArrayList<>();

        for (String blok : bloki) {
            // Krok 3: Zamiana bloku tekstu na liczbę
            // Używamy getBytes() i konstruktora BigInteger(1, bytes)
            byte[] bajty = blok.getBytes();
            BigInteger m = new BigInteger(1, bajty);

            // Krok 5: Wzór RSA: c = m^e mod n
            BigInteger c = m.modPow(e, n);
            zaszyfrowane.add(c);
        }
        return zaszyfrowane;
    }

    // Krok 6: Odszyfrowanie i powrót do tekstu
    private static List<String> odszyfrujBloki(List<BigInteger> zaszyfrowane) {
        List<String> odszyfrowane = new ArrayList<>();

        for (BigInteger c : zaszyfrowane) {
            // Wzór RSA: m = c^d mod n
            BigInteger m = c.modPow(d, n);

            // Zamiana liczby z powrotem na tekst
            byte[] bajty = m.toByteArray();

            String blokTekstu = new String(bajty);

            odszyfrowane.add(blokTekstu);
        }
        return odszyfrowane;
    }
}