/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package edu.avo.udptestl;

import edu.avo.udpiolibrary.DataConsumer;
import edu.avo.udpiolibrary.Receiver;
import edu.avo.udpiolibrary.Sender;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketException;

/**
 *
 * @author palma
 */
public class UdpTestLS implements DataConsumer{

    private final Sender sender;

    public UdpTestLS() throws SocketException {
        DatagramSocket s=new DatagramSocket(60000);
        sender=new Sender(s);
        Receiver receiver=new Receiver(s, 100);
        receiver.setConsumer(this);
    }

    
    
    public static void main(String[] args) throws SocketException {
        new UdpTestLS();
        
        
    }


    @Override
    public void consumeData(byte[] data, int dataLength, InetAddress address, int port) {
        if(data!=null){
            String s=new String(data,0,dataLength);
            System.out.println(s);
            sender.send(s.toUpperCase(), address, port);
        }else{
            sender.send("", address, port);
        }
    }
}
