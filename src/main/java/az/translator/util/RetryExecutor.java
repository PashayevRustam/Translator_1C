package az.translator.util;

public class RetryExecutor {

    @FunctionalInterface
    public interface Retryable<T> {
        T execute() throws Exception;
    }

    public static <T> T execute(
            Retryable<T> action,
            int attempts) throws Exception {

        Exception lastException = null;

        for (int i = 1; i <= attempts; i++) {

            try {

                return action.execute();

            } catch (Exception ex) {

                lastException = ex;

                System.out.printf(
                        "Попытка %d из %d завершилась ошибкой:%n%s%n",
                        i,
                        attempts,
                        ex.getMessage()
                );

                if (i < attempts) {

                    System.out.println("Повторяем запрос...\n");

                    Thread.sleep(2000);

                }

            }

        }

        throw lastException;
    }

}