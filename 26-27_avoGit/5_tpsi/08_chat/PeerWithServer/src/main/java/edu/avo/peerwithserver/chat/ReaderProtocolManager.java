/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.avo.peerwithserver.chat;

import edu.avo.tcpiolibrary.MessageConsumer;
import java.util.Arrays;

/**
 *
 * @author palma
 */
public class ReaderProtocolManager implements MessageConsumer {

    private final CommandConsumer consumer;

    public ReaderProtocolManager(CommandConsumer consumer) {
        this.consumer = consumer;
    }

    @Override
    public void consumeMessage(String message) {
        String[] array = message.split(":");
        switch (array[0]) {
            case "USERS_LIST" -> {
                if (array.length != 1) {
                    String [] nicks=new String[array.length-1];
                    System.arraycopy(array, 1, nicks, 0, array.length-1);
                    Arrays.sort(nicks);
                    consumer.doAddList(nicks);
                }else {
                    consumer.doError("6");
                }
            }
            case "LEFT" -> {
                if (array.length ==2 ) {
                    consumer.doLeftUser(array[1]);
                }else {
                    if(array.length!=1){
                        consumer.doError("6");
                    }
                }
            }
            case "MESSAGE" -> {
                if (array.length == 3) {
                    consumer.doMessage(array[1], array[2]);
                } else {
                    consumer.doError("6");
                }
            }
            case "PRIVATE_MESSAGE" -> {
                if (array.length == 3) {
                    consumer.doPrivateMessage(array[1], array[2]);
                } else {
                    consumer.doError("6");
                }
            }
            case "YOUR_PRIVATE_MESSAGE" -> {
                if (array.length == 3) {
                    consumer.doYourPrivateMessage(array[1], array[2]);
                } else {
                    consumer.doError("6");
                }
            }
            case "JOIN" -> {
                if (array.length == 2) {
                    consumer.doJoinUser(array[1]);
                } else {
                    consumer.doError("6");
                }
            }
            case "NEW_NICK" -> {
                if (array.length == 3) {
                    consumer.doNewNick(array[1], array[2]);
                } else {
                    consumer.doError("6");
                }
            }
            case "ERROR" -> {
                if(array.length==2){
                    consumer.doError(array[1]);  
                }else{
                    consumer.doError("7");  
                }
            }
            default -> {
                consumer.doError("5");
            }
        }
    }

}
