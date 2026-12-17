/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.avo.udptest;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketException;
import javax.swing.JOptionPane;

/**
 *
 * @author palma
 */
public class UdpTestC {
    
    public static void main(String[] args) throws SocketException, IOException {
        DatagramSocket ds=new DatagramSocket();
        byte [] buffer=new byte[255];        
        String s=JOptionPane.showInputDialog("Invio");
        DatagramPacket packet=new DatagramPacket(s.getBytes(), s.length(),InetAddress.getByName("127.0.0.1"),60000);
        while(true){
            ds.send(packet);
            packet=new DatagramPacket(buffer, buffer.length);
            ds.receive(packet);
            JOptionPane.showMessageDialog(null,new String(packet.getData(),0,packet.getLength()));
            s=JOptionPane.showInputDialog("Invio");
            packet.setData(s.getBytes(),0,s.length());
            packet.setAddress(packet.getAddress());
            packet.setPort(packet.getPort());
        }
    }
}
