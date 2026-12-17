import java.util.concurrent.locks.ReentrantLock;

public class Account {
    private final int id;
    private long balance;
    private final ReentrantLock lock = new ReentrantLock();

    public Account(int id, long initialBalance) {
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Начальный баланс не может быть отрицательным");
        }
        this.id = id;
        this.balance = initialBalance;
    }

    public int getId() {
        return id;
    }

    public ReentrantLock getLock() {
        return lock;
    }

    public long getBalance() {
        return balance;
    }

    public void add(long amount) {
        balance += amount;
    }

    public boolean subtract(long amount) {
        if (balance < amount) {
            return false;
        }
        balance -= amount;
        return true;
    }
}