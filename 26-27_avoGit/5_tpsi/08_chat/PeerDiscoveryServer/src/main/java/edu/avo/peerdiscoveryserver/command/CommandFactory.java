/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.avo.peerdiscoveryserver.command;

/**
 *
 * @author palma
 */
public class CommandFactory {

    public static Command createCommand(ConnectionData data, String type) {
        Command command;

        switch (type) {
            case "JOIN" -> {
                command = new ConnectCommand();
            }
            case "MESSAGE" -> {
                command = new MessageCommand();
            }
            case "PRIVATE_MESSAGE" -> {
                command = new PrivateMessageCommand();
            }
            case "LEFT" -> {
                command = new LeftCommand();
            }
            case "NEW_NICK" -> {
                command = new NewNickCommand();
            }
            default -> {
                command = new ErrorCommand();
            }
        }
        return command;
    }
}
