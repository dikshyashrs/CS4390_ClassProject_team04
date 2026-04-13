/**
 * Handles the TCP clients
 */

import java.io.*;
import java.net.*;
import java.util.Objects;


class TCPClient {

    /***
     * checks if a name is valid
     * @param name
     * @return true if name is valid, false if not
     */
    public static boolean isValidName(String name) {
        return (!name.isEmpty()) && (!name.contains(" "));
    }

    /***
     * checks if a math expression is valid
     * @param mathExpr
     * @return true if name is valid, false if not
     */
    public static boolean isValidMathExpr(String mathExpr) {
        return !(mathExpr.matches("[^0-9+\\-*/()]+"));
    }

    String clientName;
    Integer serverPort;
    final String HOST_IP_ADDR = "127.0.0.1";

    public TCPClient(Integer _serverPort, String _clientName) {
        serverPort = _serverPort;
        if (isValidName(_clientName)) {
            clientName = _clientName;
        } else {
            clientName = null;
        }
    }

    public void runClient() throws IOException {
        String ackFromServer = "0";
        System.out.println("Client is running: ");

        boolean closing = false;

        Socket clientSocket = new Socket(HOST_IP_ADDR, serverPort);

        BufferedReader inFromUser =
                new BufferedReader(new InputStreamReader(System.in));
        BufferedReader inFromServer =
                new BufferedReader(new
                        InputStreamReader(clientSocket.getInputStream()));
        DataOutputStream outToServer =
                new DataOutputStream(clientSocket.getOutputStream());

        boolean receivedAck1 = false;
        while (!receivedAck1) {
            if (clientName == null) {
                System.out.println("Invalid name, please try again");
                String newName = inFromUser.readLine();
                if (isValidName(newName)) {
                    clientName = newName;
                }
            } else {
                outToServer.writeBytes(clientName + '\n');

                ackFromServer = inFromServer.readLine();
                System.out.println(ackFromServer);
                if (ackFromServer.contains("1") && ackFromServer.contains("ACK")) {
                    receivedAck1 = true;

                } else if (ackFromServer.contains("0") && ackFromServer.contains("ACK") ) {
                    // if name is not accepted, close and reconnect with a new name
                    clientSocket.close();
                    clientSocket = new Socket(HOST_IP_ADDR, serverPort);
                    clientName = null;
                }
            }
        }

        // after setting type, check that it is valid (this will occur name is correct, not duplicate)
        while (!closing) {
            System.out.println("Enter a math expression with no spaces; maximum length is 300 characters. To close your connection, enter 'EXIT'.");
            String mathExpression = inFromUser.readLine();
            if (mathExpression.toLowerCase().contains("exit")) {
                // send EXIT message to server
                outToServer.writeBytes("EXIT\n");
                closing = true;
            } else if (!isValidMathExpr(mathExpression)) {
                // check expressions before ending them to the server
                System.out.println("Invalid expression; please try again");
            } else {
                // send math expression to server (space-separated)
                outToServer.writeBytes("CALC " + clientName + " " + mathExpression + "\n");

                // this is blocking - will wait for response
                String resultFromServer = inFromServer.readLine();

                // split out result
                String[] mathResult = resultFromServer.split(" ");
                if (mathResult.length >= 2 && Objects.equals(mathResult[0], "RES")) {
                    System.out.println("Result from server: " + mathResult[1]);
                } else {
                    System.out.println("Invalid response received from server");
                }
            }
        }

        clientSocket.close();
    }

    static void main(String[] args) throws Exception {
        try {
            TCPClient tcpClient = new TCPClient(Integer.parseInt(args[0]), args[1]);
            tcpClient.runClient();
        } catch (ArrayIndexOutOfBoundsException|NumberFormatException e) {
            System.out.println("Incorrect or missing arguments, please add a valid port number");
        }
    }
}