

import java.io.*;
import java.net.*;
import java.util.Objects;

/**
 * Handles the TCP client. The main method runs the client with arguments provided by the user.
 */
class TCPClient {

    /***
     * checks if a client name is valid (not empty and has no spaces)
     * @param name client name
     * @return true if name is valid, false if not
     */
    public static boolean isValidName(String name) {
        return (!name.isEmpty()) && (!name.contains(" "));
    }

    String clientName;
    Integer serverPort;
    String serverIp;
    // final String HOST_IP_ADDR = "127.0.0.1";

    /***
     * Create a TCPCLient object
     * @param _serverPort port number of server
     * @param _server_ip IP address of server (string)
     * @param _clientName preferred name of client
     */
    public TCPClient(Integer _serverPort,  String _server_ip, String _clientName) {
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

        boolean closing = false;

        Socket clientSocket = null;
        BufferedReader inFromUser = null;
        BufferedReader inFromServer = null;
        DataOutputStream outToServer = null;

        try {
            clientSocket = new Socket(serverIp, serverPort);

            inFromUser =
                    new BufferedReader(new InputStreamReader(System.in));
            inFromServer =
                    new BufferedReader(new
                            InputStreamReader(clientSocket.getInputStream()));
            outToServer =
                    new DataOutputStream(clientSocket.getOutputStream());


            boolean receivedAck1 = false;
            while (!receivedAck1) {
                try {
                    if (clientName == null) {
                        System.out.println("Invalid name, please try again");
                        String newName = null;

                        newName = inFromUser.readLine();

                        if (isValidName(newName)) {
                            clientName = newName;
                        }
                    } else {
                        outToServer.writeBytes(clientName + '\n');

                        ackFromServer = inFromServer.readLine();
                        System.out.println(ackFromServer);
                        if (ackFromServer.contains("1") && ackFromServer.contains("ACK")) {
                            receivedAck1 = true;

                        } else if (ackFromServer.contains("0") && ackFromServer.contains("ACK")) {
                            // if name is not accepted, close and reconnect with a new name
                            clientName = null;
                            // outToServer.writeBytes("EXIT\n");

                            inFromServer.close();
                            outToServer.close();
                            clientSocket.close();

                            clientSocket = new Socket(serverIp, serverPort);

                            inFromServer =
                                    new BufferedReader(new
                                            InputStreamReader(clientSocket.getInputStream()));
                            outToServer =
                                    new DataOutputStream(clientSocket.getOutputStream());

                        }
                    }
                } catch (IOException e) {
                    System.out.println("InputError, please try again or restart the program");
                }
            }

            // after setting type, check that it is valid (this will occur name is correct, not duplicate)
            while (!closing) {
                try {
                    System.out.println("Enter a math expression with no spaces; maximum length is 300 characters. To close your connection, enter 'EXIT'.");
                    String mathExpression = inFromUser.readLine();
                    if (mathExpression.toLowerCase().contains("exit")) {
                        // send EXIT message to server
                        outToServer.writeBytes("EXIT\n");
                        closing = true;
                    } else if (!Calculator.isValidExpression(mathExpression)) {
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
                            if (Integer.parseInt(mathResult[1]) == 1 && mathResult.length >= 3) { // valid prompt
                                System.out.println("Result from server: " + mathResult[2]);
                            } else {
                                System.out.println("Invalid math expression; please double-check your syntax");
                            }
                        } else {
                            System.out.println("Invalid response received from server");
                        }
                    }
                } catch (IOException e) {
                    System.out.println("InputError, please try again");
                }
            }

        } catch (IOException e) {
            System.out.println("Error occurred in connection. Please run again with a new port number.");
        }
    }

    static void main(String[] args) throws Exception {
        try {
            TCPClient tcpClient = new TCPClient(Integer.parseInt(args[0]), args[1], args[2]);
            tcpClient.runClient();
        } catch (ArrayIndexOutOfBoundsException | NumberFormatException e) {
            System.out.println("Incorrect or missing arguments, please add a valid port number");
        }
    }
}