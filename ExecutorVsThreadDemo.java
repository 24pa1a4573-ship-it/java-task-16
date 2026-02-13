import java.util.*;
import java.util.concurrent.*;

public class ExecutorVsThreadDemo {

    static class Task implements Callable<Void> {
        private final int id;

        Task(int id) {
            this.id = id;
        }

        @Override
        public Void call() throws Exception {
            if (id == 3) {
                throw new RuntimeException("Task failed: " + id);
            }
            Thread.sleep(500); // simulate real work
            System.out.println("Task " + id + " executed by " + Thread.currentThread().getName());
            return null;
        }
    }

    public static void main(String[] args) throws Exception {

        /* ================= ExecutorService Approach ================= */
        System.out.println("=== ExecutorService Execution ===");
        long executorStart = System.currentTimeMillis();

        ExecutorService executor = Executors.newFixedThreadPool(3);
        List<Future<Void>> futures = new ArrayList<>();

        for (int i = 1; i <= 5; i++) {
            futures.add(executor.submit(new Task(i)));
        }

        for (Future<Void> future : futures) {
            try {
                future.get(); // monitor task execution
            } catch (ExecutionException e) {
                System.out.println("Handled error: " + e.getCause().getMessage());
            }
        }

        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.SECONDS);

        long executorEnd = System.currentTimeMillis();
        System.out.println("ExecutorService time: " + (executorEnd - executorStart) + " ms\n");

        /* ================= Manual Thread Approach ================= */
        System.out.println("=== Manual Thread Execution ===");
        long threadStart = System.currentTimeMillis();

        List<Thread> threads = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            int id = i;
            Thread t = new Thread(() -> {
                try {
                    Thread.sleep(500);
                    System.out.println("Task " + id + " executed by " + Thread.currentThread().getName());
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            });
            threads.add(t);
            t.start();
        }

        for (Thread t : threads) {
            t.join();
        }

        long threadEnd = System.currentTimeMillis();
        System.out.println("Manual threads time: " + (threadEnd - threadStart) + " ms");
    }
}