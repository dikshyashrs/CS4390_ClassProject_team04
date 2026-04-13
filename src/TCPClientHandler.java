/***
 * Part of the server that handles separate threads for each client
 */

import java.io.*;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;

public class TCPClientHandler implements Runnable {
    private BlockingQueue<Message> serverMessageQueue;
    // protected Integer nodeId;
    protected String clientName;
    Socket sock;


    public TCPClientHandler(Socket _sock, BlockingQueue<Message> _serverMessageQueue, String _clientName) {
        serverMessageQueue = _serverMessageQueue;
        clientName = _clientName;
        sock = _sock;
    }

    public void readMessages(Socket clientSocket) {
        BufferedReader reader;
        boolean closing = false;
        try {

            reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            System.out.println(clientName + " Read Thread Starting");

            while (!closing) {
                try {
                    String message = reader.readLine();

                    String[] messageSplit = message.split(" ");

                    if (messageSplit.length == 0) {
                        // todo: error?
                    } else {
                        switch (messageSplit[0]) {
                            case "CALC":
                                if (messageSplit.length == 3) {
                                    System.out.println("Received message");
                                    serverMessageQueue.put(new Message(messageSplit[1], messageSplit[2]));
                                }
                                break;
                            case "EXIT":
                                closing = true;
                                serverMessageQueue.put(new Message(clientName, true));
                                clientSocket.close();
                                break;
                            default:
                                // todo: handle error?
                                break;
                        }
                    }

                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    public void run() {
        //Listens for a connection to be made to this socket and accepts it
        //The method blocks until a connection is made

        readMessages(sock);
    }
}
