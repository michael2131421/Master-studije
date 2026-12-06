package rs.raf.pds;

/**
 * Poredi svih pet implementacija brojača.
 */
public class CounterBenchmark {
    private static final int MAX_TICKS = 1_000_000;
    private static final int RUNS = 10;

    @FunctionalInterface
    private interface CounterTest {
        long execute(int maxTicks) throws InterruptedException;
    }

    private static final class Statistics {
        private int incorrectRuns;
        private long maxDeviation;
        private long totalTimeNanos;

        void add(long result, long elapsedNanos) {
            if (result != 0) {
                incorrectRuns++;
            }

            // Rezultat je zbir +1 i -1 operacija; odstupanje merimo od očekivane nule.
            long deviation = Math.abs(result);
            if (deviation > maxDeviation) {
                maxDeviation = deviation;
            }

            totalTimeNanos += elapsedNanos;
        }

        double averageTimeMillis() {
            return totalTimeNanos / (double) RUNS / 1_000_000.0;
        }
    }

    private static long runCounter(CounterTest test) throws InterruptedException {
        long start = System.nanoTime();
        long result = test.execute(MAX_TICKS);
        return result;
    }

    private static void benchmark(String name, CounterTest test) throws InterruptedException {
        Statistics statistics = new Statistics();

        for (int i = 0; i < RUNS; i++) {
            long start = System.nanoTime();
            long result = test.execute(MAX_TICKS);
            long elapsed = System.nanoTime() - start;
            statistics.add(result, elapsed);
        }

        System.out.println(name);
        System.out.println("  Broj rezultata razlicitih od 0: " + statistics.incorrectRuns);
        System.out.println("  Najvece odstupanje od 0: " + statistics.maxDeviation);
        System.out.printf("  Srednje vreme izvrsavanja: %.3f ms%n",
                statistics.averageTimeMillis());
        System.out.println();
    }

    private static long testCounter(int maxTicks) throws InterruptedException {
        Counter.Cell cell = new Counter.Cell();
        Counter up = new Counter(cell, 1, maxTicks);
        Counter down = new Counter(cell, -1, maxTicks);
        return runWorkers(up, down, cell::get);
    }

    private static long testCounterSync(int maxTicks) throws InterruptedException {
        CounterSync.CellSync cell = new CounterSync.CellSync();
        CounterSync up = new CounterSync(cell, 1, maxTicks);
        CounterSync down = new CounterSync(cell, -1, maxTicks);
        return runWorkers(up, down, cell::get);
    }

    private static long testCounterLock(int maxTicks) throws InterruptedException {
        CounterLock.CellLock cell = new CounterLock.CellLock();
        CounterLock up = new CounterLock(cell, 1, maxTicks);
        CounterLock down = new CounterLock(cell, -1, maxTicks);
        return runWorkers(up, down, cell::get);
    }

    private static long testCounterAtom(int maxTicks) throws InterruptedException {
        CounterAtom.CellAtom cell = new CounterAtom.CellAtom();
        CounterAtom up = new CounterAtom(cell, 1, maxTicks);
        CounterAtom down = new CounterAtom(cell, -1, maxTicks);
        return runWorkers(up, down, cell::get);
    }

    private static long testCounterAdder(int maxTicks) throws InterruptedException {
        CounterAdder.CellAdder cell = new CounterAdder.CellAdder();
        CounterAdder up = new CounterAdder(cell, 1, maxTicks);
        CounterAdder down = new CounterAdder(cell, -1, maxTicks);
        return runWorkers(up, down, cell::get);
    }

    @FunctionalInterface
    private interface ResultReader {
        long get();
    }

    private static long runWorkers(Runnable up, Runnable down, ResultReader resultReader)
            throws InterruptedException {
        Thread upWorker = new Thread(up);
        Thread downWorker = new Thread(down);

        upWorker.start();
        downWorker.start();

        try {
            upWorker.join();
            downWorker.join();
        } catch (InterruptedException e) {
            // Prekid prosleđujemo dalje nakon što označimo trenutnu nit kao prekinutu.
            Thread.currentThread().interrupt();
            throw e;
        }

        return resultReader.get();
    }

    public static void main(String[] args) {
        try {
            System.out.println("Counter benchmark: " + RUNS + " pokretanja, "
                    + MAX_TICKS + " inkrement/dekrement operacija po niti");
            System.out.println();

            benchmark("Counter (bez sinhronizacije)", CounterBenchmark::testCounter);
            benchmark("CounterSync (synchronized)", CounterBenchmark::testCounterSync);
            benchmark("CounterLock (ReentrantLock)", CounterBenchmark::testCounterLock);
            benchmark("CounterAtom (AtomicLong)", CounterBenchmark::testCounterAtom);
            benchmark("CounterAdder (LongAdder)", CounterBenchmark::testCounterAdder);
        } catch (InterruptedException e) {
            // Glavna nit je prekinuta; prekid ne treba ignorisati.
            Thread.currentThread().interrupt();
            System.err.println("Benchmark je prekinut.");
        }
    }
}
