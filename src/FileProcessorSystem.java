import java.io.IOException;

public class FileProcessorSystem {
    public static void main() throws IOException {
        int noOfFiles = 25;
        String dirName = "generated-files";

        FileGenerator fileGenerator = new FileGenerator(noOfFiles, dirName);
        fileGenerator.generateFiles();
    }
}