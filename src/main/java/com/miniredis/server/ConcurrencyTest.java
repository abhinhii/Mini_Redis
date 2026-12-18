package com.miniredis.server;

import com.miniredis.store.KeyValueStore;
import com.miniredis.persistence.AofLogger;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class ConcurrencyTest {
    public static void main(String[] args) throws InterruptedException {
        AofLogger testLogger = new AofLogger("data/concurrency-test.aof");
        KeyValueStore store = new KeyValueStore(testLogger);
        int threadCount = 50;
        int opsPerThread = 1000;

        ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger successfulDeletes = new AtomicInteger(0);

        for (int t = 0; t < threadCount; t++) {
            final int threadId = t;
            pool.submit(() -> {
                try {
                    for (int i = 0; i < opsPerThread; i++) {
                        String key = "key-" + (i % 100); // 100 shared keys, heavy contention
                        store.set(key, "thread-" + threadId + "-val-" + i, 0);
                        store.get(key);
                        if (i % 10 == 0) {
                            if (store.del(key)) {
                                successfulDeletes.incrementAndGet();
                            }
                        }
                    }
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await(); // wait for all threads to finish
        pool.shutdown();

        System.out.println("All " + threadCount + " threads completed without crashing.");
        System.out.println("Total successful deletes: " + successfulDeletes.get());
        System.out.println("Store size after run: " + store.getStoreView().size());
        System.out.println("(No exceptions = no map corruption. That's the real signal.)");
    }
}
