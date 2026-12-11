/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.avo.peerdiscoveryserver.command;

import edu.avo.tcpiolibrary.MessageConsumer;

/**
 *
 * @author palma
 */
public class CommunicationManager implements MessageConsumer{
    private final ConnectionData data;

    public CommunicationManager(ConnectionData data) {
        this.data=data;
        Command join=CommandFactory.createCommand(data,"JOIN");
        join.execute(data, null);
    }
    
    Command command;
    @Override
    public void consumeMessage(String message) {
       String []array=message.split(":");
       command=CommandFactory.createCommand(data,array[0]);
       String parameter=null;
       if(array.length==2){
           parameter=array[1];
       }else{
           if(array.length==3){
               parameter=array[2]+":"+array[1];
           }
       }
       command.execute(data, parameter);
    }
    
}
