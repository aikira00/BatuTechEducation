package edu.avo;

import javax.swing.*;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class UDPExampleServer {
    public static void main(String[] args) {

        try(DatagramSocket ds = new DatagramSocket(60000)){
            DatagramPacket packet;
            byte[] buf =new byte[255];
            String s;
            while(true){
                packet = new DatagramPacket(buf, buf.length);
                ds.receive(packet);

                s = new String(packet.getData(), 0, packet.getLength()).toUpperCase();
                buf = s.getBytes();

                packet = new DatagramPacket(buf, 0, buf.length, packet.getAddress(), packet.getPort());
                ds.send(packet);
            }
        }
        catch(IOException exIO){
            throw new RuntimeException(exIO.getCause() + exIO.getMessage());
        }

    }
}