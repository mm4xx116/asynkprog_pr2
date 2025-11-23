package PR2;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import java.util.concurrent.*;

class MultiplicationTask implements Callable<List<Integer>> {
    private final List<Integer> chunk;
    private final int multiplier;

    public MultiplicationTask(List<Integer> chunk, int multiplier) {
        this.chunk = chunk;
        this.multiplier = multiplier;
    }

    @Override
    public List<Integer> call() throws Exception {
        List<Integer> result = new ArrayList<>();
        Thread.sleep(100); 
        
        for (Integer number : chunk) {
            result.add(number * multiplier);
        }
        return result;
    }
}

public class PR2 {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Random random = new Random();

        try {
            System.out.println("=== Асинхронна обробка масиву (Варіант 1) ===");

            System.out.print("Введіть мінімальне число діапазону (наприклад, -100): ");
            int minRange = scanner.nextInt();

            System.out.print("Введіть максимальне число діапазону (наприклад, 100): ");
            int maxRange = scanner.nextInt();

            System.out.print("Введіть множник для чисел: ");
            int multiplier = scanner.nextInt();

            long startTime = System.currentTimeMillis();

            int arraySize = 40 + random.nextInt(21);
            List<Integer> initialArray = new ArrayList<>();
            for (int i = 0; i < arraySize; i++) {
                initialArray.add(random.nextInt(maxRange - minRange + 1) + minRange);
            }

            System.out.println("\nЗгенерований масив (" + arraySize + " елементів): " + initialArray);
            System.out.println("--------------------------------------------------");

            CopyOnWriteArrayList<Integer> finalResultList = new CopyOnWriteArrayList<>();
            
            int numberOfThreads = 4;
            ExecutorService executorService = Executors.newFixedThreadPool(numberOfThreads);
            List<Future<List<Integer>>> futures = new ArrayList<>();

            int chunkSize = (int) Math.ceil((double) arraySize / numberOfThreads);
            
            for (int i = 0; i < arraySize; i += chunkSize) {
                int end = Math.min(i + chunkSize, arraySize);
                List<Integer> subList = initialArray.subList(i, end);
                
                Callable<List<Integer>> task = new MultiplicationTask(subList, multiplier);
                futures.add(executorService.submit(task));
            }

            for (Future<List<Integer>> future : futures) {
                try {
                    while (!future.isDone()) {
                        Thread.sleep(10);
                    }

                    if (!future.isCancelled()) {
                        List<Integer> partResult = future.get();
                        finalResultList.addAll(partResult);
                    } else {
                        System.out.println("Задачу було скасовано.");
                    }
                    
                } catch (InterruptedException | ExecutionException e) {
                    e.printStackTrace();
                }
            }

            executorService.shutdown();

            long endTime = System.currentTimeMillis();

            System.out.println("--------------------------------------------------");
            System.out.println("Результат (помножений масив): " + finalResultList);
            System.out.println("Кількість елементів у результаті: " + finalResultList.size());
            
            System.out.println("Час роботи програми: " + (endTime - startTime) + " мс");

        } finally {
            scanner.close();
        }
    }
}