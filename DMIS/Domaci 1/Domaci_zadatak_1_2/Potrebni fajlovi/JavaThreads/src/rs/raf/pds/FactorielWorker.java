package rs.raf.pds;

import java.util.concurrent.atomic.AtomicInteger;

public class FactorielWorker implements Runnable{

	static class FactorielValue {
		double value = 1.0;
		
		AtomicInteger currentValue;
		
		FactorielValue(int factValue){
			currentValue = new AtomicInteger(factValue);
		}
		public int getNextNumber() {
			return currentValue.getAndDecrement();
		}
		public synchronized void mul(double val) {
			value *= val;
		}
		
		public synchronized double get() {
			return value;
		}
	}
	
	public static final int FACTORIEL_NUMBER = 150;
	public static final int NUM_THREADS = 3;
	
	private FactorielValue fact;
	
	FactorielWorker(FactorielValue fact){
		this.fact = fact;
	}
	
	@Override
	public void run() {
		double tempValue = 1.0;
		
		while(true) {
			int nextValue = fact.getNextNumber();	// ovo je atomska operacija, koristi se atomska promenljiva pa ne treba da se stiti sa lock-om!
			
			// Tekuća vrednost ce svaki put da se smanji za 1, pa moze da ode ispod 1
			// To je signal za worker nit da zavrsi rad
			if (nextValue <=1)	
				break;
			tempValue *= nextValue;
			//factResult.mul(nextValue); moze i ovako, s tim sto je onda donja naredba suvisna
		}
		fact.mul(tempValue);
	}
	
	public static void main(String[] args) {
		// Inicijalizujemo pocetnu vrednost za racunanje faktorijela
		FactorielValue fv = new FactorielValue(FACTORIEL_NUMBER);
		
		Thread[] threads = new Thread[NUM_THREADS];
		
		long t = System.nanoTime();
		
		for (int i=0; i< NUM_THREADS; i++) {
			FactorielWorker fw = new FactorielWorker(fv); // Referenca na zajednicki objekat FactorielValue se deli svim nitima
			threads[i] = new Thread(fw);
			threads[i].start();
		}
		
		// Čekanje da sve niti završe svoj rad
		for (int i=0; i<NUM_THREADS; i++)
			try {
				threads[i].join();
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		
		System.out.printf("Faktorijel od %d je %f\nIzracunat za vreme %f ms\n", FACTORIEL_NUMBER, fv.get(), (double)(System.nanoTime()-t)/10000000.0);
	}

	

}
