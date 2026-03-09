import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.Callable;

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
