/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.avo.udpiolibrary;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketException;



/**
 *
 * @author MULTI01
 */
public class Receiver implements Runnable{
    private final DatagramSocket socket;
    private DataConsumer consumer;
    private DatagramPacket packetIn;
    int bufferLength;
    private byte[] buffer;
    
    public Receiver(DatagramSocket socket, int bufferLength) {
            this.socket=socket;
            this.bufferLength=bufferLength;
            buffer=new byte[bufferLength];
            packetIn=new DatagramPacket(buffer, bufferLength);
            
    }
    
    public void setConsumer(DataConsumer consumer){
        this.consumer=consumer;
        Thread t=new Thread(this);
        t.start();
    }


        @Override
        public void run(){
            try {                
                while(packetIn.getLength()!=0){
                    packetIn=new DatagramPacket(buffer, bufferLength);
                    socket.receive(packetIn);
                    consumer.consumeData(packetIn.getData(),packetIn.getLength(), packetIn.getAddress(),packetIn.getPort());
                }
            } catch (SocketException ex) {
                throw new RuntimeException(ex);
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        }
        
}
