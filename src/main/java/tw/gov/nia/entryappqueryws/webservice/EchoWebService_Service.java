/**
 * EchoWebService_Service.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package tw.gov.nia.entryappqueryws.webservice;

public interface EchoWebService_Service extends javax.xml.rpc.Service {
    public java.lang.String getEchoWebServicePortAddress();

    public tw.gov.nia.entryappqueryws.webservice.EchoWebService_PortType getEchoWebServicePort() throws javax.xml.rpc.ServiceException;

    public tw.gov.nia.entryappqueryws.webservice.EchoWebService_PortType getEchoWebServicePort(java.net.URL portAddress) throws javax.xml.rpc.ServiceException;
}
