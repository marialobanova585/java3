import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        final int ACCOUNTS_COUNT = 10;
        final long INITIAL_BALANCE = 1000;
        final int TRANSFERS_COUNT = 5000;
        final int THREADS_COUNT = 8;

        Bank bank = new Bank();

        for (int i = 0; i < ACCOUNTS_COUNT; i++) {
            bank.createAccount(INITIAL_BALANCE);
        }

        bank.deposit(bank.getAccount(0), 500);
        bank.withdraw(bank.getAccount(1), 200);
        bank.withdraw(bank.getAccount(2), 999999);

        long totalBefore = bank.getTotalMoney();
        System.out.println("Общая сумма до переводов: " + totalBefore);

        ExecutorService executor = Executors.newFixedThreadPool(THREADS_COUNT);
        AtomicInteger success = new AtomicInteger();
        AtomicInteger failed = new AtomicInteger();

        for (int i = 0; i < TRANSFERS_COUNT; i++) {
            executor.submit(() -> {
                Random random = new Random();
                int fromId = random.nextInt(ACCOUNTS_COUNT);
                int toId = random.nextInt(ACCOUNTS_COUNT);
                long amount = random.nextInt(500) + 1;

                boolean ok = bank.transfer(bank.getAccount(fromId), bank.getAccount(toId), amount);
                if (ok) {
                    success.incrementAndGet();
                } else {
                    failed.incrementAndGet();
                }
            });
        }

        executor.shutdown();
        executor.awaitTermination(1, TimeUnit.MINUTES);

        long totalAfter = bank.getTotalMoney();
        boolean noNegative = true;

        System.out.println("\nБалансы счетов:");
        for (int i = 0; i < bank.getAccountCount(); i++) {
            long balance = bank.getAccount(i).getBalance();
            System.out.println("Счёт " + i + ": " + balance);
            if (balance < 0) {
                noNegative = false;
            }
        }

        System.out.println("\nУспешных переводов: " + success.get());
        System.out.println("Отклонённых переводов: " + failed.get());
        System.out.println("Общая сумма до: " + totalBefore);
        System.out.println("Общая сумма после: " + totalAfter);
        System.out.println("Сумма сохранилась: " + (totalBefore == totalAfter));
        System.out.println("Отрицательных балансов нет: " + noNegative);
        System.out.println("Записей в журнале: " + bank.getLog().size());

        System.out.println("\nПоследние записи журнала:");
        bank.getLog().printLast(5);

        bank.getLog().saveToFile("transactions.log");
        System.out.println("\nЖурнал сохранён в файл transactions.log");
    }
}