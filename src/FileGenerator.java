import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.FileTime;
import java.time.Instant;

public record FileGenerator(int noOfFiles, String dirName) {
    public void generateFiles() throws IOException {
        Path directory = Paths.get(dirName);
        if (!Files.exists(directory)) {
            Files.createDirectory(directory);
        }

        Instant baseTime = Instant.now();
        CustomDateTimeFormatter customDateTimeFormatter = new CustomDateTimeFormatter();

        for (int i = 1; i <= noOfFiles; i++) {
            Path file = directory.resolve("file" + i + ".txt");
            try (BufferedWriter writer = Files.newBufferedWriter(file)) {
                writer.write("File Number " + i + "\n");

                FileTime time = FileTime.from(baseTime.plusSeconds(i));
                Files.setLastModifiedTime(file, time);

                writer.write("Created Time: " + customDateTimeFormatter.getFormattedDateTime(time.toInstant()));
                writer.newLine();

                for (int j = 0; j < 10000; j++) {
                    writer.write("Line " + j);
                    writer.newLine();
                }
            }
        }

        System.out.println("Generated " + noOfFiles + " files in " + dirName + " directory");
    }
}