/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.avo.peerdiscoveryserver.miniwebserver;

import edu.avo.tcpiolibrary.MessageConsumer;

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
        String[] array = message.split(" ");
        switch (array[0]) {
            case "GET" -> {
                if (array[1].contains("HTTP")) {
                    consumer.doGET("index.html");
                } else {
                    consumer.doGET(array[1]);
                }

            }
            case "POST" -> {

            }
            case "PUT" -> {

            }
            case "DELETE" -> {

            }
            default -> {
                consumer.doError(1);
            }
        }
    }
}
