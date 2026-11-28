package output;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

// adds timestamp
public class TimestampOutput extends OutputDecorator {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");

    public TimestampOutput(Output wrapped) {
        super(wrapped);
    }

    @Override
    public void println(String message) {
        if (message.isEmpty()) {
            wrapped.println(message);   // keep blank separator lines clean
            return;
        }
        wrapped.println("[" + LocalTime.now().format(FORMAT) + "] " + message);
    }
}