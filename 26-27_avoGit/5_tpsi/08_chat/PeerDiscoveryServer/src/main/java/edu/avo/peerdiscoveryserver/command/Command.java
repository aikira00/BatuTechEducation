/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package edu.avo.peerdiscoveryserver.command;



/**
 *
 * @author palma
 */
public interface Command {
    void execute(ConnectionData data,String parameters);
}
