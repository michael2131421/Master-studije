package rs.raf.pds.v2.z2;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

public class TransactionProcessingWorker implements Runnable{

	public static volatile boolean running = true;
	
	private final BlockingQueue<Payment> transactionsQueue;
	ConcurrentHashMap<Integer, Account> bankAccounts;
	
	public TransactionProcessingWorker(BlockingQueue<Payment> transactionsQueue, ConcurrentHashMap<Integer, Account> bankAccounts) {
		this.transactionsQueue = transactionsQueue;
		this.bankAccounts = bankAccounts;
	}

	@Override
	public void run() {
		while (running) {
			Payment p = null;

			try {
				p = transactionsQueue.poll(100, TimeUnit.MILLISECONDS);
			} catch (InterruptedException e) {
				// Ako je nit prekinuta, cuvamo status prekida i zavrsavamo rad.
				Thread.currentThread().interrupt();
				break;
			}

			if (p != null)
				process(p);
		}
	}
	
	private void process(Payment p) {
		Account acc1 = bankAccounts.get(p.accountId1);
		Account acc2 = bankAccounts.get(p.accountId2);
		
		if (acc1.getId() < acc2.getId())
			synchronized(acc1) {
				synchronized(acc2) {
					acc1.addAmount(p.amount);
					acc2.subAmount(p.amount);
			 }
			}
		else 
			synchronized(acc2) {
				synchronized(acc1) {
					 acc1.addAmount(p.amount);
					 acc2.subAmount(p.amount);
				}
			}
	}
	
	public static void main(String[] args) {
		final int BOUND = 50;
		final int N_WORKERS = Runtime.getRuntime().availableProcessors();
		final int MAX_ACCOUNT_ID = 50;
		final int MAX_AMOUNT = 1000;
		final int MAX_PAYMENTS = 100;
		
		// B1: Dodavanjem 1 obezbedjujemo da broj klijenata nikada ne bude nula.
		final int NUM_PAYMENT_CLIENTS = (int) (((double)BOUND)*Math.random()) + 1;
		BlockingQueue<Payment> transactionsQueue = new LinkedBlockingQueue<Payment>(BOUND);
		CountDownLatch synchronizer = new CountDownLatch(NUM_PAYMENT_CLIENTS);
		
		ConcurrentHashMap<Integer, Account> bankAccounts = initAccounts(MAX_ACCOUNT_ID);
		
		for (int i=0; i<NUM_PAYMENT_CLIENTS; i++) {
			Thread t = new Thread(
					new PaymentClient(transactionsQueue, synchronizer, MAX_ACCOUNT_ID, MAX_AMOUNT, MAX_PAYMENTS));
			t.setName("Payment-Client-"+i);
			t.start();
		}
		
		Thread[] tWorkers = new Thread[N_WORKERS];
		for (int i=0; i<N_WORKERS; i++) {
			TransactionProcessingWorker tpw = new TransactionProcessingWorker(transactionsQueue, bankAccounts);
			tWorkers[i]= new Thread(tpw);
			tWorkers[i].start();
		}
		
		try {
			synchronizer.await();
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		running = false;
		try {
			for (int i=0; i<N_WORKERS; i++)
				tWorkers[i].join();
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		System.out.println("Ukupno Payment Client-a:"+NUM_PAYMENT_CLIENTS);	
		System.out.println("Ukupno stanje po racunima:");
		// B1: Uklonjeno je nepotrebno cekanje od 5 sekundi nakon join() poziva.
		
		int totalBalance = 0;
		for (int i=1; i<=MAX_ACCOUNT_ID; i++) {
			Account acc = bankAccounts.get(i);
			System.out.printf("Account %d, stanje=%d\n", acc.getId(), acc.getBalance());
			totalBalance += acc.getBalance();
		}
		System.out.println("Ukupan zbirni iznos je "+totalBalance);
	}
	public static ConcurrentHashMap<Integer, Account> initAccounts(int maxAccountId) {
		ConcurrentHashMap<Integer, Account> accounts = new ConcurrentHashMap<Integer, Account>();
		for (int i=1; i<=maxAccountId; i++) {
			Account acc = new Account(i, 0);
			accounts.put(i, acc);
		}
		
		return accounts;
    }

}
