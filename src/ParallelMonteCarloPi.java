import java.util.Locale;
import java.util.SplittableRandom;
import java.util.concurrent.atomic.AtomicLong;

public class ParallelMonteCarloPi {
    private static final long ITERATIONS = 1_000_000_000L;
    private static final long SEED = 42;

    public static void main(String[] args) throws InterruptedException {
        int threadCount;
        if (args.length == 0) {
            threadCount = Runtime.getRuntime().availableProcessors();
            System.out.println("Кількість потоків не задано, використано кількість ядер: " + threadCount);
        } else {
            try {
                threadCount = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.out.println("Аргумент має бути цілим числом (кількість потоків).");
                return;
            }
            if (threadCount < 1) {
                System.out.println("Кількість потоків має бути не менше 1.");
                return;
            }
        }

        AtomicLong insideCircle = new AtomicLong();
        Thread[] threads = new Thread[threadCount];

        long start = System.nanoTime();
        for (int i = 0; i < threadCount; i++) {
            long points = ITERATIONS / threadCount;
            if (i < ITERATIONS % threadCount) {
                points++;
            }
            threads[i] = new Thread(new Worker(points, SEED + i, insideCircle));
            threads[i].start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
        double timeMs = (System.nanoTime() - start) / 1_000_000.0;

        double pi = 4.0 * insideCircle.get() / ITERATIONS;
        System.out.println("PI is " + String.format(Locale.US, "%.5f", pi));
        System.out.println("THREADS " + threadCount);
        System.out.println("ITERATIONS " + String.format(Locale.US, "%,d", ITERATIONS));
        System.out.println("TIME " + String.format(Locale.US, "%.2f", timeMs) + "ms");
    }

    private static class Worker implements Runnable {
        private final long points;
        private final long seed;
        private final AtomicLong insideCircle;

        Worker(long points, long seed, AtomicLong insideCircle) {
            this.points = points;
            this.seed = seed;
            this.insideCircle = insideCircle;
        }

        @Override
        public void run() {
            SplittableRandom random = new SplittableRandom(seed);
            long inside = 0;
            for (long i = 0; i < points; i++) {
                double x = random.nextDouble();
                double y = random.nextDouble();
                if (x * x + y * y <= 1.0) {
                    inside++;
                }
            }
            insideCircle.addAndGet(inside);
        }
    }
}
