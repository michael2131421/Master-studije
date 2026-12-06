package rs.raf.pds;

import java.util.concurrent.atomic.LongAdder;

/**
 * Peta varijanta brojača koja koristi LongAdder.
 */
public class CounterAdder implements Runnable {
    public static int MAX_TICKS = 100000;

    static class CellAdder {
        private final LongAdder value = new LongAdder();

        public void inc(long delta) {
            value.add(delta);
        }

        public long get() {
            return value.sum();
        }
    }

    public int ticks = -1;

    private final CellAdder cell;
    private final int delta;
    private final int maxTicks;

    CounterAdder(CellAdder cell, int delta, int maxTicks) {
        this.cell = cell;
        this.delta = delta;
        this.maxTicks = maxTicks;
    }

    @Override
    public void run() {
        ticks = 0;
        while (ticks < maxTicks) {
            cell.inc(delta);
            ++ticks;
        }
    }

    public static void main(String[] args) {
        CellAdder cell = new CellAdder();

        CounterAdder up = new CounterAdder(cell, 1, MAX_TICKS);
        CounterAdder down = new CounterAdder(cell, -1, MAX_TICKS);

        Thread upWorker = new Thread(up);
        Thread downWorker = new Thread(down);

        upWorker.start();
        downWorker.start();

        try {
            upWorker.join();
            downWorker.join();
        } catch (InterruptedException e) {
            // Prekid glavne niti treba sačuvati kako pozivalac ne bi izgubio informaciju o prekidu.
            Thread.currentThread().interrupt();
            return;
        }

        System.out.println("Konacna vrednost: " + cell.get());
    }
}
