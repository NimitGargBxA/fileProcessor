import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class CustomDateTimeFormatter {
    private static final DateTimeFormatter dateTimeFormatter =
            DateTimeFormatter.ofPattern("dd:MM:yyyy:HH:mm:ss.SSS")
                    .withZone(ZoneId.systemDefault());

    public String getFormattedDateTime(Instant instant) {
        return dateTimeFormatter.format(instant);
    }
}
