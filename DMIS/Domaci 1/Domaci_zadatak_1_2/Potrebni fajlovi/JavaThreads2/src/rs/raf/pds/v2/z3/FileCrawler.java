package rs.raf.pds.v2.z3;

import java.io.File;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;

public class FileCrawler implements Runnable{
	
	private final BlockingQueue<File> fileQueue;
	private final File root;
	
	FileCrawler(BlockingQueue<File> fileQueue, File root){
		this.fileQueue = fileQueue;
		this.root = root;
		
	}
	public void run() {
		try {
			crawl(root);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}
	private void crawl(File root) throws InterruptedException {
		File[] entries = root.listFiles();
		if (entries != null) {
			for (File entry : entries)
				if (entry.isDirectory()) {
					System.out.println("Indeksiranje direktorijuma:"+entry.getPath());
					crawl(entry);
				}
				else //if (!alreadyIndexed(entry))
					fileQueue.put(entry);
		}
	}
	public static void startIndexing(File root) {
		final int BOUND = 100;
		final int N_CONSUMERS = Runtime.getRuntime().availableProcessors();
		
		List<Thread> producers = new LinkedList<Thread>(); 
		Thread[] consumers = new Thread[N_CONSUMERS];
		
		BlockingQueue<File> queue = new LinkedBlockingQueue<File>(BOUND);
		ConcurrentHashMap<String, File> indexMap = new ConcurrentHashMap<String, File>();
		
		for (File f : root.listFiles()) {
			Thread t = new Thread(new FileCrawler(queue, f));
			producers.add(t);
			t.start();
		}
		System.out.printf("Startovano %d producer-a\n", producers.size());
		
		for (int i = 0; i < N_CONSUMERS; i++) {
			consumers[i] = new Thread(new Indexer(queue, indexMap));
			consumers[i].setName("Consumer-"+(i+1));
			consumers[i].start();
		}
		
		// Čekanje da završe!
		for (Thread producer: producers)
			try {
				producer.join();
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		
		for (int i = 0; i < N_CONSUMERS; i++) {
			consumers[i].interrupt();
		}
		for (int i = 0; i < N_CONSUMERS; i++) {
			try {
				consumers[i].join();
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		System.out.printf("Zavrseno indeksiranje. Ukupno %d fajlova!\n", indexMap.size());
	}
	
	public static void main(String[] args) {
		if (args.length != 1) {
			System.out.println("Startovanje: FileCrawl naziv_direktorijuma");
			System.exit(0);
		}
		File root = new File(args[0]);
		startIndexing(root);
	}
}
