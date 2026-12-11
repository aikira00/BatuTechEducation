/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.avo.peerdiscoveryserver.miniwebserver;

import java.util.Map;

/**
 *
 * @author palma
 */
public interface CommandConsumer {

    void doGET(String resource);

    void doPOST(Map<String, String> headers, String body);

    public void doPUT(Map<String, String> headers, String body);

    public void doDELETE(String resource, Map<String, String> headers, String message);

    public void doError(int errorNumber);

}
