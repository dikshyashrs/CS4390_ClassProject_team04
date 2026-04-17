import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;
import java.util.Objects;

/**
 * Handles the TCP client. The main method runs the client with arguments provided by the user.
 */
class TCPClient {

    /***
     * checks if a client name is valid (not empty and has no semicolons)
     * @param name client name
     * @return true if name is valid, false if not
     */
    public static boolean isValidName(String name) {
        return (!name.isEmpty()) && (!name.contains(";")) && (name.length() <= 300);
    }

    String clientName;
    Integer serverPort;
    String serverIp;

    // internal parameters
    boolean closing = false;
    Socket clientSocket = null;
    BufferedReader inFromUser = null;
    BufferedReader inFromServer = null;
    DataOutputStream outToServer = null;

    /***
     * Create a TCPClient object
     * @param _serverPort port number of server
     * @param _server_ip IP address of server (string)
     * @param _clientName preferred name of client
     */
    public TCPClient(Integer _serverPort, String _server_ip, String _clientName) {
        serverPort = _serverPort;
        if (isValidName(_clientName)) {
            clientName = _clientName;
        } else {
            clientName = null;
        }
        serverIp = _server_ip;
    }

    /***
     * Runs a loop which checks for Math calculation input from the user.
     */
    public void runClient() {
        String ackFromServer = "0";
        System.out.println("Client is running: ");

        try {

            // init socket and streams
            clientSocket = new Socket(serverIp, serverPort);

            inFromUser =
                    new BufferedReader(new InputStreamReader(System.in));
            inFromServer =
                    new BufferedReader(new
                            InputStreamReader(clientSocket.getInputStream()));
            outToServer =
                    new DataOutputStream(clientSocket.getOutputStream());

            // Add shutdown hook: If interrupted: send "EXIT"
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                // send EXIT message to server
                if (!closing) {
                    try {
                        outToServer.writeBytes("EXIT\n");
                    } catch (IOException e) {
                        System.out.println("Failed to notify server of interruption.");
                    }
                    closing = true;
                }
            }));


            // continue reconnecting while the server sends back failed connections
            boolean receivedAck1 = false;
            while (!receivedAck1) {
                try {
                    if (clientName == null || clientSocket == null) {
                        // need to prompt for new name
                        System.out.println("Invalid name, please try again. Name should be less than 300 characters and contain no semicolons.");
                        String newName = null;

                        newName = inFromUser.readLine();

                        if (isValidName(newName)) {
                            clientName = newName;
                        }

                        // need to reconnect
                        if (clientSocket == null) {

                            clientSocket = new Socket(serverIp, serverPort);

                            inFromServer =
                                    new BufferedReader(new
                                            InputStreamReader(clientSocket.getInputStream()));
                            outToServer =
                                    new DataOutputStream(clientSocket.getOutputStream());
                        }

                    } else {
                        // send name to server
                        ProtocolHelper.createAndSendMessage("JOIN", clientName, outToServer);

                        ackFromServer = inFromServer.readLine();
                        if (ackFromServer.contains("1") && ackFromServer.contains("ACK")) {
                            receivedAck1 = true;

                        } else if (ackFromServer.contains("0") && ackFromServer.contains("ACK")) {
                            // if name is not accepted, close and reconnect with a new name
                            clientName = null;

                            inFromServer.close();
                            outToServer.close();
                            clientSocket.close();
                            clientSocket = null;
                        }
                    }
                } catch (IOException e) {
                    System.out.println("InputError, please try again or restart the program");
                }
            }

            // after setting type, check that it is valid (this will occur name is correct, not duplicate)
            while (!closing && !clientSocket.isClosed()) {
                System.out.println("Enter a math expression; maximum length is 300 characters and numbers should not be longer than 15 digits. To close your connection, enter 'EXIT'.");
                String mathExpression = inFromUser.readLine();
                if (mathExpression.toLowerCase().contains("exit")) {
                    // send EXIT message to server
                    outToServer.writeBytes("EXIT\n");
                    closing = true;
                } else if (!Calculator.isValidExpression(mathExpression) || mathExpression.length() > 300) {
                    // check expressions before ending them to the server
                    System.out.println("Invalid expression; please try again");
                } else {
                    // send math expression to server (space-separated)
                    ProtocolHelper.createAndSendMessage("CALC", clientName + ";" + mathExpression, outToServer);

                    // this is blocking - will wait for response
                    String resultFromServer = inFromServer.readLine();

                    // split out result
                    String[] mathResult = resultFromServer.split(";");
                    if (mathResult.length >= 2 && Objects.equals(mathResult[0], "RES")) {
                        if (Integer.parseInt(mathResult[1]) == 1 && mathResult.length >= 3) { // valid prompt
                            System.out.println("Result from server: " + mathResult[2]);
                        } else {
                            System.out.println("Invalid math expression; please double-check your syntax");
                        }
                    } else {
                        System.out.println("Invalid response received from server");
                    }
                }
            }

        } catch (IOException e) {
            System.out.println("Connection Error occurred. Please double check your server address and port number and run again.");
        }
    }

    public static void main(String[] args) {
        try {
            TCPClient tcpClient = new TCPClient(Integer.parseInt(args[0]), args[1], args[2]);
            tcpClient.runClient();
        } catch (ArrayIndexOutOfBoundsException | NumberFormatException e) {
            System.out.println("Incorrect or missing arguments, please add a valid port number");
        }
    }
}