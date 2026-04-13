/**
 * Handles the TCP connections - includes a connection handler that creates threads and
 * a central calculation handler that does calculation for all requesting threads
 */

import java.io.*;
import java.net.*;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

class TCPServer {
    // one single incomingMessageQueue manages input from all threads to the server
    // this is a BlockingQueue to prevent synchronization issues
    private BlockingQueue<Message> incomingMessageQueue;
    private Map<String, Socket> outgoingSocketsByName;

    class MathThread implements Runnable {
        public void run() {
            try {
                while (!closing) {
                    if (!incomingMessageQueue.isEmpty()) {
                        Message mathMessage = incomingMessageQueue.take();
                        if (mathMessage.exit) {
                            outgoingSocketsByName.get(mathMessage.name).close();
                            outgoingSocketsByName.remove(mathMessage.name);

                            System.out.println("Closed socket " + mathMessage.name);
                        } else {
                            System.out.println("Received math string " + mathMessage.message + " from " + mathMessage.name);

                            // do math
                            Integer result = Calculator.calculate(mathMessage.message);

                            // send response: RES result
                            System.out.println("Math result: sending " + result);
                            DataOutputStream outputStream = new DataOutputStream(outgoingSocketsByName.get(mathMessage.name).getOutputStream());
                            outputStream.writeBytes("RES " + result + "\n");
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    Integer port;
    // boolean to help shut down and close the connection
    boolean closing = false;

    // constant var
    static final String FILENAME = "connections.log";

    TCPServer(Integer _port) {
        port = _port;
        outgoingSocketsByName = new HashMap<String, Socket>();
    }

    private void logConnectionStart(String clientName, Date connectionTime) {
        // TODO: set actual log specs
        String outputLine = connectionTime.getTime() + "|" + clientName + "|" + "\n";
        try {
            // append to file
            FileWriter fileWriter = new FileWriter(FILENAME, true);
            fileWriter.write(outputLine);
            fileWriter.close();
        } catch (IOException e) {
            System.out.println("Error writing to log file: " + e.getMessage());
        }
    }

    void runServer() throws IOException {
        incomingMessageQueue = new LinkedBlockingQueue<>();

        ServerSocket welcomeSocket = new ServerSocket(port);

        while (!closing) {

            System.out.println("Server is UP and running!");
            Socket connectionSocket = welcomeSocket.accept();

            Thread t = new Thread(new MathThread());
            t.start();

            // todo: move below into thread, or complete it asynchronously
            String clientName;

            BufferedReader inFromClient = new BufferedReader(new InputStreamReader(connectionSocket.getInputStream()));

            DataOutputStream outToClient =
                    new DataOutputStream(connectionSocket.getOutputStream());

            clientName = inFromClient.readLine();

            System.out.println("Server received client name " + clientName);

            if (outgoingSocketsByName.containsKey(clientName)) {
                // ack is 0 if client name already exists
                // todo: make this into a real packet based on design
                outToClient.writeBytes("ACK 0\n");

                // close connection - force client to re-request
                connectionSocket.close();
            } else {
                // ack is 1 if successful connection
                // todo: make this into a real packet based on design
                System.out.println("Sending acknowledgement");
                outToClient.writeBytes("ACK 1\n");

                outgoingSocketsByName.put(clientName, connectionSocket);

                TCPClientHandler clientConnection = new TCPClientHandler(connectionSocket, incomingMessageQueue, clientName);
                Thread thread = new Thread(clientConnection);
                thread.start();

                logConnectionStart(clientName, new Date());
            }
        }

    }

    public static void main(String[] args) throws Exception {
        try {
            Integer inputPort = Integer.parseInt(args[0]);

            // todo: check that port is valid

            TCPServer server = new TCPServer(inputPort);
            server.runServer();
        } catch (NumberFormatException e) {
            System.out.println("Incorrect or missing arguments, please add a valid port number");
        }
    }

}


