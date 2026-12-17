/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.avo.udptestl;

import edu.avo.udpiolibrary.DataConsumer;
import edu.avo.udpiolibrary.Receiver;
import edu.avo.udpiolibrary.Sender;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketException;
import java.net.UnknownHostException;
import javax.swing.JOptionPane;

/**
 *
 * @author palma
 */
public class UdpTestLC implements DataConsumer {

    private final Sender sender;
    private String st;

    public UdpTestLC() throws SocketException, UnknownHostException {
        DatagramSocket s = new DatagramSocket();
        sender = new Sender(s);
        Receiver receiver = new Receiver(s, 100);
        receiver.setConsumer(this);
        st = JOptionPane.showInputDialog("");
        if (st != null) {
            sender.send(st.getBytes(), InetAddress.getByName("127.0.0.1"), 60000);
        } else {
            sender.send("", InetAddress.getByName("127.0.0.1"), 60000);
        }
    }

    public static void main(String[] args) throws SocketException, UnknownHostException {
        new UdpTestLC();

    }

    @Override
    public void consumeData(byte[] data, int dataLength, InetAddress address, int port) {
        if (dataLength!=0 && st!=null) {
            String s = new String(data, 0, dataLength);
            JOptionPane.showMessageDialog(null, s);
            st = JOptionPane.showInputDialog("");
            if (st != null) {
                sender.send(st.getBytes(), address, port);
            } else {
                sender.send("", address, port);
            }
        }
    }
}
