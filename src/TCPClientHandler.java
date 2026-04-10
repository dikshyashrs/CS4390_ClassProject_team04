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
        try {

            reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            System.out.println(clientName + " Read Thread Starting");

            while (true) {
                try {
                    String name = reader.readLine();
                    String message = reader.readLine();

                    System.out.println("Received message");
                    serverMessageQueue.put(new Message(name, message));
                } catch (IOException e) {
                    e.printStackTrace();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            // todo: reader.close();
        } catch (IOException e) {

        }

    }

    public void run() {
        //Listens for a connection to be made to this socket and accepts it
        //The method blocks until a connection is made

        readMessages(sock);
    }
}
