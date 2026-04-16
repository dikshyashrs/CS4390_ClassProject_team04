/***
 * Part of the server that handles separate threads for each client
 */

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;

public class TCPClientHandler implements Runnable {
    private final BlockingQueue<Message> serverMessageQueue;
    protected String clientName;
    Socket sock;
    boolean closingThread = false;


    public TCPClientHandler(Socket _sock, BlockingQueue<Message> _serverMessageQueue, String _clientName) {
        serverMessageQueue = _serverMessageQueue;
        clientName = _clientName;
        sock = _sock;
    }

    /***
     * For a given socket connection with a particular client, manage incoming messages for the server.
     * @param clientSocket pre-established socket for connection with client
     */
    public void readMessages(Socket clientSocket) {
        BufferedReader reader;


        // start read thread; if it is not successful, back out
        try {
            reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            System.out.println(clientName + " Read Thread Starting");


            // Run a thread to read incoming messages for the given socket
            while (!closingThread && !clientSocket.isClosed()) {
                String message = reader.readLine();

                if (message == null) {
                    // connection has been closed by client or network event; print error and end handler
                    closingThread = true;
                    System.out.println("Connection closed by client or parent server. Closing thread.");
                } else {        // message was successfully received
                    // split message on semicolon
                    String[] messageSplit = message.split(";");

                    if (messageSplit.length == 0) {
                        System.out.println("Error; no data sent");
                    } else {
                        switch (messageSplit[0]) {
                            case "CALC":
                                if (messageSplit.length == 3) {
                                    serverMessageQueue.put(new Message(messageSplit[1], messageSplit[2]));
                                }
                                break;
                            case "EXIT":
                                closingThread = true;
                                serverMessageQueue.put(new Message(clientName, true));
                                clientSocket.close();
                                break;
                            default:
                                System.out.println("Received invalid message from client");
                                break;
                        }
                    }
                }

            }
        } catch (InterruptedException | IOException e) {
            System.out.println("Client thread interrupted; client is safely closing");
            closingThread = true;
        }

        System.out.println("Client thread for " + clientName + " is closing");
    }

    public void run() {
        readMessages(sock);
    }
}
