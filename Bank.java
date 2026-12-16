import java.util.ArrayList;
import java.util.List;

public class Bank {
    private final List<Account> accounts = new ArrayList<>();
    private final TransactionLog log = new TransactionLog();

    public TransactionLog getLog() {
        return log;
    }

    public Account createAccount(long initialBalance) {
        Account account = new Account(accounts.size(), initialBalance);
        accounts.add(account);
        log.add("Создан счёт " + account.getId() + " с балансом " + initialBalance);
        return account;
    }

    public int getAccountCount() {
        return accounts.size();
    }

    public Account getAccount(int id) {
        return accounts.get(id);
    }

    public boolean deposit(Account account, long amount) {
        if (amount <= 0) {
            return false;
        }
        account.getLock().lock();
        try {
            account.add(amount);
            log.add("Пополнение счёта " + account.getId() + " на " + amount);
            return true;
        } finally {
            account.getLock().unlock();
        }
    }

    public boolean withdraw(Account account, long amount) {
        if (amount <= 0) {
            return false;
        }
        account.getLock().lock();
        try {
            boolean ok = account.subtract(amount);
            if (ok) {
                log.add("Снятие со счёта " + account.getId() + " суммы " + amount);
            } else {
                log.add("ОТКАЗ: недостаточно средств на счёте " + account.getId() + " для снятия " + amount);
            }
            return ok;
        } finally {
            account.getLock().unlock();
        }
    }

    public boolean transfer(Account from, Account to, long amount) {
        if (amount <= 0 || from.getId() == to.getId()) {
            return false;
        }

        Account first = from.getId() < to.getId() ? from : to;
        Account second = from.getId() < to.getId() ? to : from;

        first.getLock().lock();
        try {
            second.getLock().lock();
            try {
                if (!from.subtract(amount)) {
                    log.add("ОТКАЗ: перевод " + from.getId() + " -> " + to.getId()
                            + " на " + amount + " (недостаточно средств)");
                    return false;
                }
                to.add(amount);
                log.add("Перевод " + from.getId() + " -> " + to.getId() + " на " + amount);
                return true;
            } finally {
                second.getLock().unlock();
            }
        } finally {
            first.getLock().unlock();
        }
    }

    public long getTotalMoney() {
        long sum = 0;
        for (Account account : accounts) {
            sum += account.getBalance();
        }
        return sum;
    }
}
