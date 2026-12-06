package rs.raf.pds;

import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicInteger;

public class FactorielWorker implements Runnable {

    static class FactorielValue {
        // BigInteger omogućava tačan rezultat i za faktorijele koji prevazilaze opseg double tipa.
        private BigInteger value = BigInteger.ONE;

        private final AtomicInteger currentValue;

        FactorielValue(int factValue) {
            currentValue = new AtomicInteger(factValue);
        }

        public int getNextNumber() {
            // AtomicInteger obezbeđuje da svaka nit dobije jedinstven sledeći broj.
            return currentValue.getAndDecrement();
        }

        public synchronized void mul(BigInteger val) {
            // Svaka nit predaje svoj lokalni međuproizvod samo jednom; upis je zaštićen.
            value = value.multiply(val);
        }

        public synchronized BigInteger get() {
            return value;
        }
    }

    private final FactorielValue fact;

    FactorielWorker(FactorielValue fact) {
        this.fact = fact;
    }

    @Override
    public void run() {
        // Međuproizvod se računa lokalno, bez zaključavanja zajedničkog rezultata u petlji.
        BigInteger tempValue = BigInteger.ONE;

        while (true) {
            int nextValue = fact.getNextNumber();

            // Brojevi manji od 2 ne menjaju faktorijel; time su pokriveni i 0! i 1!.
            if (nextValue <= 1) {
                break;
            }

            tempValue = tempValue.multiply(BigInteger.valueOf(nextValue));
        }

        // Zajednički rezultat se ažurira samo jednom po niti.
        fact.mul(tempValue);
    }

    public static void main(String[] args) {
        int factorialNumber = 150;
        int numThreads = 3;

        // Argumenti komandne linije imaju oblik: <broj> <broj_niti>.
        // Podrazumevane vrednosti ostaju 150 i 3 ako argumenti nisu prosleđeni.
        try {
            if (args.length > 2) {
                throw new IllegalArgumentException("Očekuju se najviše dva argumenta: <broj> <broj_niti>.");
            }
            if (args.length >= 1) {
                factorialNumber = Integer.parseInt(args[0]);
            }
            if (args.length == 2) {
                numThreads = Integer.parseInt(args[1]);
            }
            if (factorialNumber < 0) {
                throw new IllegalArgumentException("Broj za faktorijel ne može biti negativan.");
            }
            if (numThreads <= 0) {
                throw new IllegalArgumentException("Broj niti mora biti pozitivan.");
            }
        } catch (NumberFormatException e) {
            System.err.println("Argumenti moraju biti celi brojevi: <broj> <broj_niti>.");
            return;
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
            return;
        }

        FactorielValue fv = new FactorielValue(factorialNumber);
        Thread[] threads = new Thread[numThreads];

        long startTime = System.nanoTime();

        for (int i = 0; i < numThreads; i++) {
            FactorielWorker fw = new FactorielWorker(fv);
            threads[i] = new Thread(fw);
            threads[i].start();
        }

        // Glavna nit čeka završetak svih radnika pre čitanja konačnog rezultata.
        try {
            for (int i = 0; i < numThreads; i++) {
                threads[i].join();
            }
        } catch (InterruptedException e) {
            // Čuvamo status prekida i ne prikazujemo nepotpun rezultat.
            Thread.currentThread().interrupt();
            System.err.println("Izračunavanje je prekinuto.");
            return;
        }

        // nanoTime meri nanosekunde; deljenje sa 1_000_000 daje milisekunde.
        double elapsedMillis = (System.nanoTime() - startTime) / 1_000_000.0;

        System.out.println("Faktorijel od " + factorialNumber + " je:");
        System.out.println(fv.get());
        System.out.printf("Izračunat za vreme %.3f ms%n", elapsedMillis);
    }
}
