package rs.raf.pds.v2.z2;

import java.util.concurrent.atomic.AtomicInteger;

public class Account {
	
	private final int accountId;
	private AtomicInteger balance;
	
	public Account(int accountId, int balance) {
		this.accountId = accountId;
		this.balance = new AtomicInteger(balance);
	}
	public int getId() {
		return accountId;
	}
	public void addAmount(int value) {
		balance.addAndGet(value);
	}
	
	public void subAmount(int value) {
		balance.addAndGet(-value);
	}
	
	public int getBalance() {
		return balance.get();
	}
	
}
