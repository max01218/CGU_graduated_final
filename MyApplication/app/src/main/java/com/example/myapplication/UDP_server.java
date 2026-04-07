package com.example.myapplication;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketException;

public class UDP_server implements Runnable {
    private final int port;

    public UDP_server(int port) {
        this.port = port;
    }

    @Override
    public void run() {

        DatagramSocket serverSocket = null;

        /**
         * Bind the client socket to the port on which you expect to
         * read incoming messages
         */
        try {
            /**
             * Create a byte array buffer to store incoming data. If the message length
             * exceeds the length of your buffer, then the message will be truncated. To avoid this,
             * you can simply instantiate the buffer with the maximum UDP packet size, which
             * is 65506
             */

            serverSocket = new DatagramSocket(port);
            byte[] buffer = new byte[65507];

            // Set a timeout of 3000 ms for the client.
            serverSocket.setSoTimeout(3000);
            while (true) {
                DatagramPacket datagramPacket = new DatagramPacket(buffer, 0, buffer.length);

                /**
                 * The receive method will wait for 3000 ms for data.
                 * After that, the client will throw a timeout exception.
                 */
                serverSocket.receive(datagramPacket);

                String receivedMessage = new String(datagramPacket.getData());
                double pos = Double.parseDouble(receivedMessage);
                System.out.println(pos);
            }
        } catch (SocketException e) {
            e.printStackTrace();
        } catch (IOException e) {
            System.out.println("Timeout. Client is closing.");
        }
        finally
        {
            if (serverSocket != null)
            {
                serverSocket.close();
            }
        }
    }
}
