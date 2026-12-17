/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package edu.avo.udptest;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketException;

/**
 *
 * @author palma
 */
public class UdpTestS {

    public static void main(String[] args) throws SocketException, IOException {
        DatagramSocket ds=new DatagramSocket(60000);
        byte [] buffer=new byte[255];
        DatagramPacket packet=new DatagramPacket(buffer, buffer.length);
        while(true){
            ds.receive(packet);
            String s=new String(packet.getData(),0, packet.getLength());
            s=s.toUpperCase();
            packet.setData(s.getBytes(),0,s.getBytes().length);
            ds.send(packet);
        }
    }
}
