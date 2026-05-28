/**
 * ExitCheckWebService_ServiceLocator.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package tw.gov.nia.entryappqueryws.webservice;

public class ExitCheckWebService_ServiceLocator extends org.apache.axis.client.Service implements tw.gov.nia.entryappqueryws.webservice.ExitCheckWebService_Service {

    public ExitCheckWebService_ServiceLocator() {
    }


    public ExitCheckWebService_ServiceLocator(org.apache.axis.EngineConfiguration config) {
        super(config);
    }

    public ExitCheckWebService_ServiceLocator(java.lang.String wsdlLoc, javax.xml.namespace.QName sName) throws javax.xml.rpc.ServiceException {
        super(wsdlLoc, sName);
    }

    // Use to get a proxy class for ExitCheckWebServicePort
    private java.lang.String ExitCheckWebServicePort_address = "http://168.203.20.244:8080/entryappqueryws/ExitCheckWebService";

    public java.lang.String getExitCheckWebServicePortAddress() {
        return ExitCheckWebServicePort_address;
    }

    // The WSDD service name defaults to the port name.
    private java.lang.String ExitCheckWebServicePortWSDDServiceName = "ExitCheckWebServicePort";

    public java.lang.String getExitCheckWebServicePortWSDDServiceName() {
        return ExitCheckWebServicePortWSDDServiceName;
    }

    public void setExitCheckWebServicePortWSDDServiceName(java.lang.String name) {
        ExitCheckWebServicePortWSDDServiceName = name;
    }

    public tw.gov.nia.entryappqueryws.webservice.ExitCheckWebService_PortType getExitCheckWebServicePort() throws javax.xml.rpc.ServiceException {
       java.net.URL endpoint;
        try {
            endpoint = new java.net.URL(ExitCheckWebServicePort_address);
        }
        catch (java.net.MalformedURLException e) {
            throw new javax.xml.rpc.ServiceException(e);
        }
        return getExitCheckWebServicePort(endpoint);
    }

    public tw.gov.nia.entryappqueryws.webservice.ExitCheckWebService_PortType getExitCheckWebServicePort(java.net.URL portAddress) throws javax.xml.rpc.ServiceException {
        try {
            tw.gov.nia.entryappqueryws.webservice.ExitCheckWebServiceSoapBindingStub _stub = new tw.gov.nia.entryappqueryws.webservice.ExitCheckWebServiceSoapBindingStub(portAddress, this);
            _stub.setPortName(getExitCheckWebServicePortWSDDServiceName());
            return _stub;
        }
        catch (org.apache.axis.AxisFault e) {
            return null;
        }
    }

    public void setExitCheckWebServicePortEndpointAddress(java.lang.String address) {
        ExitCheckWebServicePort_address = address;
    }

    /**
     * For the given interface, get the stub implementation.
     * If this service has no port for the given interface,
     * then ServiceException is thrown.
     */
    public java.rmi.Remote getPort(Class serviceEndpointInterface) throws javax.xml.rpc.ServiceException {
        try {
            if (tw.gov.nia.entryappqueryws.webservice.ExitCheckWebService_PortType.class.isAssignableFrom(serviceEndpointInterface)) {
                tw.gov.nia.entryappqueryws.webservice.ExitCheckWebServiceSoapBindingStub _stub = new tw.gov.nia.entryappqueryws.webservice.ExitCheckWebServiceSoapBindingStub(new java.net.URL(ExitCheckWebServicePort_address), this);
                _stub.setPortName(getExitCheckWebServicePortWSDDServiceName());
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
        if ("ExitCheckWebServicePort".equals(inputPortName)) {
            return getExitCheckWebServicePort();
        }
        else  {
            java.rmi.Remote _stub = getPort(serviceEndpointInterface);
            ((org.apache.axis.client.Stub) _stub).setPortName(portName);
            return _stub;
        }
    }

    public javax.xml.namespace.QName getServiceName() {
        return new javax.xml.namespace.QName("http://entryappqueryws.nia.gov.tw/webservice", "ExitCheckWebService");
    }

    private java.util.HashSet ports = null;

    public java.util.Iterator getPorts() {
        if (ports == null) {
            ports = new java.util.HashSet();
            ports.add(new javax.xml.namespace.QName("http://entryappqueryws.nia.gov.tw/webservice", "ExitCheckWebServicePort"));
        }
        return ports.iterator();
    }

    /**
    * Set the endpoint address for the specified port name.
    */
    public void setEndpointAddress(java.lang.String portName, java.lang.String address) throws javax.xml.rpc.ServiceException {
        
if ("ExitCheckWebServicePort".equals(portName)) {
            setExitCheckWebServicePortEndpointAddress(address);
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
