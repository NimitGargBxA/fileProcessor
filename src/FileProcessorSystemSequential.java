import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NotDirectoryException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class FileProcessorSystemSequential {
    public static void main() throws IOException {
        int noOfFiles = 1000;
        String dirName = "generated-files";

        FileGenerator fileGenerator = new FileGenerator(noOfFiles, dirName);
        fileGenerator.generateFiles();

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

        System.out.println("Processing files sequentially...");

        int totalLines = 0, totalWords = 0, totalFiles = 0;

        for (Path file : files) {
            int lines = 0, words = 0;
            try (BufferedReader bufferedReader = Files.newBufferedReader(file)) {
                String line;
                while ((line = bufferedReader.readLine()) != null) {
                    lines++;
                    words += line.trim().isEmpty() ? 0 : line.trim().split(" ").length;
                }
            }
            totalFiles++;
            totalLines += lines;
            totalWords += words;

            System.out.println("File: " + file.getFileName());
            System.out.println("Lines: " + lines);
            System.out.println("Words: " + words);
            System.out.println();
        }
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
