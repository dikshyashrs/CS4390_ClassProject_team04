/**
 * Handles the TCP connections - includes a connection handler that creates threads and
 * a central calculation handler that does calculation for all requesting threads
 */

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.text.DecimalFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

class TCPServer {
    // constant vars
    static final String FILENAME = "connections.log";
    private final Map<String, Socket> outgoingSocketsByName;
    // times each server connected
    private final Map<String, Long> connectionTimes = new HashMap<>();

    // server port number (assigned in constructor)
    Integer port;
    // boolean to help shut down and close the connection
    boolean closing = false;
    // one single incomingMessageQueue manages input from all threads to the server
    // this is a BlockingQueue to prevent synchronization issues
    private BlockingQueue<Message> incomingMessageQueue;

    TCPServer(Integer _port) {
        port = _port;
        outgoingSocketsByName = new HashMap<String, Socket>();
    }

    public static void main(String[] args) throws Exception {
        try {
            Integer inputPort = Integer.parseInt(args[0]);

            TCPServer server = new TCPServer(inputPort);
            server.runServer();
        } catch (NumberFormatException e) {
            System.out.println("Incorrect or missing arguments, please add a valid port number");
        }
    }

    // writes to server log as server updates
    private synchronized void writeLog(String line) {
        try (FileWriter fw = new FileWriter(FILENAME, true)) {
            fw.write(line + "\n");
        } catch (IOException e) {
            System.out.println("Error writing to log file: " + e.getMessage());
        }
    }

    // logs client has connected to server
    private void logConnectionStart(String clientName, Socket socket) {
        String ts = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss").format(new Date());
        String ip = socket.getInetAddress().getHostAddress();
        writeLog(ts + " | CONNECT    | " + clientName + " | ip=" + ip);
        connectionTimes.put(clientName, System.currentTimeMillis());
    }

    // logs client disconnected from server
    void logConnectionEnd(String clientName) {
        String ts = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss").format(new Date());
        long start = connectionTimes.getOrDefault(clientName, System.currentTimeMillis());
        long durationSec = (System.currentTimeMillis() - start) / 1000;
        writeLog(ts + " | DISCONNECT | " + clientName + " | duration=" + durationSec + "s");
        connectionTimes.remove(clientName);
    }

    // logs the math operations requested from server
    private void logMathRequest(String clientName, String expr, String result) {
        String ts = new java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss").format(new Date());
        writeLog(ts + " | MATH_REQ   | " + clientName + " | expr=" + expr + " | result=" + result);
    }


    void runServer() throws IOException {
        incomingMessageQueue = new LinkedBlockingQueue<>();

        ServerSocket welcomeSocket = new ServerSocket(port);

        Thread mathThread = new Thread(new MathThread());
        mathThread.start();

        /*
         * Add shutdown hook to handle ctrl+c
         * Clears all threads and closes connections
         */
        Runtime.getRuntime().addShutdownHook(new Thread() {
            public void run() {
                closing = true;
                // Close all connections. Client threads will automatically shut down after connection ends.
                System.out.println("Shutting down - closing all connections");
                outgoingSocketsByName.forEach((key, socket) -> {
                    try {
                        socket.close();
                    } catch (IOException e) {
                        System.out.println("Failed to close connection for client " + key);
                    }
                });
            }
        });

        while (!closing) {
            Socket connectionSocket = welcomeSocket.accept();


            BufferedReader inFromClient = new BufferedReader(new InputStreamReader(connectionSocket.getInputStream()));

            DataOutputStream outToClient =
                    new DataOutputStream(connectionSocket.getOutputStream());

            String clientName = null;

            // split message (ex "JOIN;Client1\n") and extract name (no spaces)
            String[] fromClient = inFromClient.readLine().split(";");
            if (fromClient.length >= 2 && Objects.equals(fromClient[0], "JOIN")) {
                clientName = fromClient[1];
                System.out.println("Server received client name " + clientName);
            }

            if (clientName == null || outgoingSocketsByName.containsKey(clientName)) {
                // ack is 0 if client name already exists
                System.out.println("Sending failed acknowledgement to client " + clientName);
                ProtocolHelper.createAndSendMessage("ACK", Integer.toString(0), outToClient);

                // close connection - force client to re-request
                connectionSocket.close();
            } else {
                // ack is 1 if successful connection
                System.out.println("Sending successful acknowledgement to client " + clientName);
                logConnectionStart(clientName, connectionSocket);
                ProtocolHelper.createAndSendMessage("ACK", Integer.toString(1), outToClient);

                outgoingSocketsByName.put(clientName, connectionSocket);

                TCPClientHandler clientConnection = new TCPClientHandler(connectionSocket, incomingMessageQueue, clientName);
                Thread thread = new Thread(clientConnection);
                thread.start();
            }
        }
    }

    /***
     * Child class for handling Math calculations
     * Takes input from all client handling threads via incomingMessageQueue
     * Responds to sockets as saved in outgoingSocketsByName
     */
    class MathThread implements Runnable {
        public void run() {

            while (!closing) {
                try {
                    if (!incomingMessageQueue.isEmpty()) {
                        Message mathMessage = incomingMessageQueue.take();
                        if (mathMessage.exit) {
                            logConnectionEnd(mathMessage.name);
                            outgoingSocketsByName.get(mathMessage.name).close();
                            outgoingSocketsByName.remove(mathMessage.name);

                            System.out.println("Closed socket " + mathMessage.name);
                        } else {
                            System.out.println("Received math string " + mathMessage.message + " from " + mathMessage.name);

                            // do math
                            Double result = Calculator.calculate(mathMessage.message);
                            // convert to string; use DecimalFormat
                            // because this should not show unnecessary zeroes or decimals over 2 places
                            // String stringResult = new DecimalFormat("#.##").format(result);

                            // get output stream by name
                            DataOutputStream outputStream = new DataOutputStream(outgoingSocketsByName.get(mathMessage.name).getOutputStream());

                            // if the class is invalid, send res with valid = 0
                            if (result == null) {
                                logMathRequest(mathMessage.name, mathMessage.message, "INVALID");
                                ProtocolHelper.createAndSendMessage("RES", "0", outputStream);
                                System.out.println("Error in math calculation for client " + mathMessage.name);
                            } else {                              
                                // convert to string; use DecimalFormat
                                // because this should not show unnecessary zeroes or decimals over 2 places
                                // only runs if result is not null 
                                String stringResult = new DecimalFormat("#.##").format(result);
                                // send response: RES result
                                logMathRequest(mathMessage.name, mathMessage.message, stringResult);
                                System.out.println("Math result: sending " + result + " to client " + mathMessage.name);
                                
                                ProtocolHelper.createAndSendMessage("RES", "1;" + stringResult, outputStream);
                            }
                        }
                    }
                } catch (InterruptedException e) {
                    closing = true;
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            System.out.println("Math thread is closing");
        }
    }
}
