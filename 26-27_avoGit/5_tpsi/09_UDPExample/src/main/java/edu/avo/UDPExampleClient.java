package edu.avo;

import javax.swing.*;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class UDPExampleClient {
    public static void main(String[] args) {

        try(DatagramSocket ds = new DatagramSocket()){
            String s = JOptionPane.showInputDialog("Inserisci la stringa da mandare");
            byte[] buf = null;

            if(s!= null && !s.isEmpty()){
                buf = s.getBytes(StandardCharsets.UTF_8);
            }

            DatagramPacket packet = new DatagramPacket(buf, 0, buf.length, InetAddress.getByName("127.0.0.1"), 60000);
            while(s!= null && !s.isEmpty()){
                ds.send(packet);
                buf = new byte[255];
                packet = new DatagramPacket(buf, buf.length);
                ds.receive(packet);
                JOptionPane.showMessageDialog(null, new String(packet.getData(), 0, buf.length));
                s = JOptionPane.showInputDialog("Inserire la stringa da inviare");
                if(s!= null && !s.isEmpty()){
                    buf = s.getBytes(StandardCharsets.UTF_8);
                }
                packet = new DatagramPacket(buf, 0, buf.length, packet.getAddress(), packet.getPort());
            }
        }
        catch(IOException exIO){
            throw new RuntimeException(exIO.getCause() + exIO.getMessage());
        }

    }
}