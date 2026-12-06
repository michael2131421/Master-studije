package rs.raf.pds.v2.z3;

import java.io.File;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;

public class Indexer implements Runnable {
	private final BlockingQueue<File> queue;
	private final ConcurrentHashMap<String, File> map;
	
	private volatile int indexCounter = 0;
	
	public Indexer(BlockingQueue<File> queue, ConcurrentHashMap<String, File> map) {
		this.queue = queue;
		this.map = map;
	}
	public void run() {
		try {
			while (true) {
				
				indexFile(queue.take());
				indexCounter++;
			}
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
		System.out.printf(Thread.currentThread().getName()+" indeksirao %d fajlova\n", indexCounter);
	}

	void indexFile(File file) {
		map.put(file.getAbsolutePath(), file);
	}
	public int getCounter() {
		return indexCounter;
	}
}
