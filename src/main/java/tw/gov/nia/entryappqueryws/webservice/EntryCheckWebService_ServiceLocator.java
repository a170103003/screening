/**
 * EntryCheckWebService_ServiceLocator.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package tw.gov.nia.entryappqueryws.webservice;

public class EntryCheckWebService_ServiceLocator extends org.apache.axis.client.Service implements tw.gov.nia.entryappqueryws.webservice.EntryCheckWebService_Service {

    public EntryCheckWebService_ServiceLocator() {
    }


    public EntryCheckWebService_ServiceLocator(org.apache.axis.EngineConfiguration config) {
        super(config);
    }

    public EntryCheckWebService_ServiceLocator(java.lang.String wsdlLoc, javax.xml.namespace.QName sName) throws javax.xml.rpc.ServiceException {
        super(wsdlLoc, sName);
    }

    // Use to get a proxy class for EntryCheckWebServicePort
    private java.lang.String EntryCheckWebServicePort_address = "http://entry-app/entryappqueryws/EntryCheckWebService";

    public java.lang.String getEntryCheckWebServicePortAddress() {
        return EntryCheckWebServicePort_address;
    }

    // The WSDD service name defaults to the port name.
    private java.lang.String EntryCheckWebServicePortWSDDServiceName = "EntryCheckWebServicePort";

    public java.lang.String getEntryCheckWebServicePortWSDDServiceName() {
        return EntryCheckWebServicePortWSDDServiceName;
    }

    public void setEntryCheckWebServicePortWSDDServiceName(java.lang.String name) {
        EntryCheckWebServicePortWSDDServiceName = name;
    }

    public tw.gov.nia.entryappqueryws.webservice.EntryCheckWebService_PortType getEntryCheckWebServicePort() throws javax.xml.rpc.ServiceException {
       java.net.URL endpoint;
        try {
            endpoint = new java.net.URL(EntryCheckWebServicePort_address);
        }
        catch (java.net.MalformedURLException e) {
            throw new javax.xml.rpc.ServiceException(e);
        }
        return getEntryCheckWebServicePort(endpoint);
    }

    public tw.gov.nia.entryappqueryws.webservice.EntryCheckWebService_PortType getEntryCheckWebServicePort(java.net.URL portAddress) throws javax.xml.rpc.ServiceException {
        try {
            tw.gov.nia.entryappqueryws.webservice.EntryCheckWebServiceSoapBindingStub _stub = new tw.gov.nia.entryappqueryws.webservice.EntryCheckWebServiceSoapBindingStub(portAddress, this);
            _stub.setPortName(getEntryCheckWebServicePortWSDDServiceName());
            return _stub;
        }
        catch (org.apache.axis.AxisFault e) {
            return null;
        }
    }

    public void setEntryCheckWebServicePortEndpointAddress(java.lang.String address) {
        EntryCheckWebServicePort_address = address;
    }

    /**
     * For the given interface, get the stub implementation.
     * If this service has no port for the given interface,
     * then ServiceException is thrown.
     */
    public java.rmi.Remote getPort(Class serviceEndpointInterface) throws javax.xml.rpc.ServiceException {
        try {
            if (tw.gov.nia.entryappqueryws.webservice.EntryCheckWebService_PortType.class.isAssignableFrom(serviceEndpointInterface)) {
                tw.gov.nia.entryappqueryws.webservice.EntryCheckWebServiceSoapBindingStub _stub = new tw.gov.nia.entryappqueryws.webservice.EntryCheckWebServiceSoapBindingStub(new java.net.URL(EntryCheckWebServicePort_address), this);
                _stub.setPortName(getEntryCheckWebServicePortWSDDServiceName());
                return _stub;
            }
        }
        catch (java.lang.Throwable t) {
            throw new javax.xml.rpc.ServiceException(t);
        }
        throw new javax.xml.rpc.ServiceException("There is no stub implementation for the interface:  " + (serviceEndpointInterface == null ? "null" : serviceEndpointInterface.getName()));
    }

    /**
     * For the given interface, get the stub implementation.
     * If this service has no port for the given interface,
     * then ServiceException is thrown.
     */
    public java.rmi.Remote getPort(javax.xml.namespace.QName portName, Class serviceEndpointInterface) throws javax.xml.rpc.ServiceException {
        if (portName == null) {
            return getPort(serviceEndpointInterface);
        }
        java.lang.String inputPortName = portName.getLocalPart();
        if ("EntryCheckWebServicePort".equals(inputPortName)) {
            return getEntryCheckWebServicePort();
        }
        else  {
            java.rmi.Remote _stub = getPort(serviceEndpointInterface);
            ((org.apache.axis.client.Stub) _stub).setPortName(portName);
            return _stub;
        }
    }

    public javax.xml.namespace.QName getServiceName() {
        return new javax.xml.namespace.QName("http://entryappqueryws.nia.gov.tw/webservice", "EntryCheckWebService");
    }

    private java.util.HashSet ports = null;

    public java.util.Iterator getPorts() {
        if (ports == null) {
            ports = new java.util.HashSet();
            ports.add(new javax.xml.namespace.QName("http://entryappqueryws.nia.gov.tw/webservice", "EntryCheckWebServicePort"));
        }
        return ports.iterator();
    }

    /**
    * Set the endpoint address for the specified port name.
    */
    public void setEndpointAddress(java.lang.String portName, java.lang.String address) throws javax.xml.rpc.ServiceException {
        
if ("EntryCheckWebServicePort".equals(portName)) {
            setEntryCheckWebServicePortEndpointAddress(address);
        }
        else 
{ // Unknown Port Name
            throw new javax.xml.rpc.ServiceException(" Cannot set Endpoint Address for Unknown Port" + portName);
        }
    }

    /**
    * Set the endpoint address for the specified port name.
    */
    public void setEndpointAddress(javax.xml.namespace.QName portName, java.lang.String address) throws javax.xml.rpc.ServiceException {
        setEndpointAddress(portName.getLocalPart(), address);
    }

}
