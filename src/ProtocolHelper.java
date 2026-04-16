import java.io.DataOutputStream;
import java.io.IOException;

public class ProtocolHelper {
    // maximum length for user input data (excluding file type)
    public static final Integer MAX_INPUT_LENGTH_BYTES = 300;

    /**
     * Create a basic message to send as a string
     *
     * @param messageType  "RES", "CALC", "EXIT", etc.
     * @param data         data
     * @param outputStream output stream to current client
     */
    public static void createAndSendMessage(String messageType, String data, DataOutputStream outputStream) throws IOException {
        if (data.length() < MAX_INPUT_LENGTH_BYTES) {
            String message = messageType + ";" + data + "\n";
            outputStream.writeBytes(message);
        }
    }
}
