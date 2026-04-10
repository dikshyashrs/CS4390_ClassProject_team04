/**
 * Handles the TCP clients
 */

import java.io.*;
import java.net.*;
import java.util.Objects;

class TCPClient {

    String clientName = null;
    Integer serverPort;

    TCPClient(Integer _serverPort) {
        serverPort = _serverPort;
    }

    public void runClient() throws IOException {
        String sentence;
        String ackFromServer = "0";
        System.out.println("Client is running: ");

        boolean closing = false;

        Socket clientSocket = new Socket("127.0.0.1", serverPort);

        BufferedReader inFromUser =
                new BufferedReader(new InputStreamReader(System.in));

        BufferedReader inFromServer =
                new BufferedReader(new
                        InputStreamReader(clientSocket.getInputStream()));

        DataOutputStream outToServer =
                new DataOutputStream(clientSocket.getOutputStream());

        while (clientName == null || clientName.isEmpty()) {
            sentence = inFromUser.readLine();

            outToServer.writeBytes(sentence + '\n');

            ackFromServer = inFromServer.readLine();
            System.out.println(ackFromServer);
            if (Objects.equals(ackFromServer, "1")) {
                clientName = sentence;
            }
        }

        // todo: after setting type, check that it is valid (this will occur name is correct, not duplicate)


        while (!closing) {
            String mathExpression = inFromUser.readLine();

            //todo: decide if we want to check math expression is valid here or just inside server
            // todo: set a set amount of bits for this based on design rather than just doing lines
            outToServer.writeBytes(clientName + '\n');
            outToServer.writeBytes(mathExpression + '\n');

            // this is blocking - will wait for response
            String resultFromServer = inFromServer.readLine();

            System.out.println("FROM SERVER: " + resultFromServer);
        }

        clientSocket.close();
    }

    public static void main(String[] args) throws Exception {
        try {
            TCPClient tcpClient = new TCPClient(Integer.parseInt(args[0]));
            tcpClient.runClient();
        } catch (ArrayIndexOutOfBoundsException|NumberFormatException e) {
            System.out.println("Incorrect or missing arguments, please add a valid port number");
        }
    }
}