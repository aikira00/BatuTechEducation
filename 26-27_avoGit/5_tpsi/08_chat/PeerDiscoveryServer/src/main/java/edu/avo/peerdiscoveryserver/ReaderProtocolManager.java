/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.avo.peerdiscoveryserver;

import edu.avo.tcpiolibrary.MessageConsumer;

/**
 *
 * @author palma
 */
public class ReaderProtocolManager implements MessageConsumer {

    private CommandConsumer consumer;

    public ReaderProtocolManager(CommandConsumer consumer) {
        this.consumer = consumer;
    }

    @Override
    public void consumeMessage(String message) {
        String[] array = message.split(":");
        switch (array[0]) {
            case "LEFT" -> {
                consumer.doLeftPeer();
            }
            case "MESSAGE" -> {
                if (array.length == 2) {
                    consumer.doMessage(array[1]);
                } else {
                    consumer.doError(2);
                }
            }
            case "JOIN" -> {
                if (array.length == 2) {
                    consumer.doJoinPeer(array[1]);
                } else {
                    consumer.doError(2);
                }
            }
            case "PRIVATE_MESSAGE" -> {
                if (array.length == 3) {
                    consumer.doPrivateMessage(array[1], array[2]);
                } else {
                    consumer.doError(2);
                }
            }
            case "NEW_NICK" -> {
                if (array.length == 2) {
                    consumer.doNewNick(array[1]);
                } else {
                    consumer.doError(2);
                }
            }
            default -> {
                consumer.doError(1);
            }
        }
    }
}
