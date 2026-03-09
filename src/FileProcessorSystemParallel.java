import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NotDirectoryException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.Stream;

record FileProcessorResult(String filename, int lines, int words) {
}

record FileProcessorTask(Path file) implements Callable<FileProcessorResult> {
    @Override
    public FileProcessorResult call() throws IOException {
        int lines = 0, words = 0;
        try (BufferedReader bufferedReader = Files.newBufferedReader(file)) {
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                lines++;
                words += line.trim().isEmpty() ? 0 : line.trim().split(" ").length;
            }
        }
        return new FileProcessorResult(file.getFileName().toString(), lines, words);
    }
}

public class FileProcessorSystemParallel {
    static void main() throws IOException, ExecutionException, InterruptedException {
        String dirName = "generated-files";

        CustomDateTimeFormatter formatter = new CustomDateTimeFormatter();

        Instant startTime = Instant.now();
        System.out.println("Start Time: " + formatter.getFormattedDateTime(startTime));

        Path directory = Paths.get(dirName);
        if (!Files.isDirectory(directory)) {
            throw new NotDirectoryException("The path specified is not a directory: " + directory);
        }

        Comparator<Path> comparator = Comparator.comparing(
                (Path p) -> {
                    try {
                        return Files.getLastModifiedTime(p);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
        ).thenComparing(Path::getFileName);

        List<Path> files;
        try (Stream<Path> stream = Files.list(directory)) {
            files = stream.sorted(comparator).toList();
        }

        System.out.println("Processing files using 4 threads...");
        int totalLines = 0, totalWords = 0, totalFiles = 0;

        ExecutorService executorService = Executors.newFixedThreadPool(4);

        for (int i = 0; i <= files.size(); i += 100) {
            List<Path> batch = files.subList(i, Math.min(i + 100, files.size()));
            List<Future<FileProcessorResult>> futures = new ArrayList<>();

            for (Path file : batch) {
                futures.add(executorService.submit(new FileProcessorTask(file)));
            }

            for (Future<FileProcessorResult> future : futures) {
                FileProcessorResult result = future.get();
                totalFiles++;
                totalLines += result.lines();
                totalWords += result.words();

                System.out.println("File: " + result.filename());
                System.out.println("Lines: " + result.lines());
                System.out.println("Words: " + result.words());
                System.out.println();
            }
        }

        executorService.shutdown();

        System.out.println("----------------------------------");
        System.out.println("Summary");
        System.out.println("----------------------------------");
        System.out.println("Total Files Processed: " + totalFiles);
        System.out.println("Total Lines: " + totalLines);
        System.out.println("Total Words: " + totalWords);

        Instant endTime = Instant.now();
        System.out.println("End Time: " + formatter.getFormattedDateTime(endTime));

        long executionTimeMillis =
                java.time.Duration.between(startTime, endTime).toMillis();

        System.out.println("Total Execution Time: " + executionTimeMillis + " ms");
    }
}