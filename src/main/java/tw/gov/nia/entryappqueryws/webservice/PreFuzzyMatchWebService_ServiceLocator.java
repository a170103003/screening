/**
 * PreFuzzyMatchWebService_ServiceLocator.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package tw.gov.nia.entryappqueryws.webservice;

public class PreFuzzyMatchWebService_ServiceLocator extends org.apache.axis.client.Service implements tw.gov.nia.entryappqueryws.webservice.PreFuzzyMatchWebService_Service {

    public PreFuzzyMatchWebService_ServiceLocator() {
    }


    public PreFuzzyMatchWebService_ServiceLocator(org.apache.axis.EngineConfiguration config) {
        super(config);
    }

    public PreFuzzyMatchWebService_ServiceLocator(java.lang.String wsdlLoc, javax.xml.namespace.QName sName) throws javax.xml.rpc.ServiceException {
        super(wsdlLoc, sName);
    }

    // Use to get a proxy class for PreFuzzyMatchWebServicePort
    private java.lang.String PreFuzzyMatchWebServicePort_address = "http://168.201.5.61:8080/entryappqueryws/PreFuzzyMatchWebService";

    public java.lang.String getPreFuzzyMatchWebServicePortAddress() {
        return PreFuzzyMatchWebServicePort_address;
    }

    // The WSDD service name defaults to the port name.
    private java.lang.String PreFuzzyMatchWebServicePortWSDDServiceName = "PreFuzzyMatchWebServicePort";

    public java.lang.String getPreFuzzyMatchWebServicePortWSDDServiceName() {
        return PreFuzzyMatchWebServicePortWSDDServiceName;
    }

    public void setPreFuzzyMatchWebServicePortWSDDServiceName(java.lang.String name) {
        PreFuzzyMatchWebServicePortWSDDServiceName = name;
    }

    public tw.gov.nia.entryappqueryws.webservice.PreFuzzyMatchWebService_PortType getPreFuzzyMatchWebServicePort() throws javax.xml.rpc.ServiceException {
       java.net.URL endpoint;
        try {
            endpoint = new java.net.URL(PreFuzzyMatchWebServicePort_address);
        }
        catch (java.net.MalformedURLException e) {
            throw new javax.xml.rpc.ServiceException(e);
        }
        return getPreFuzzyMatchWebServicePort(endpoint);
    }

    public tw.gov.nia.entryappqueryws.webservice.PreFuzzyMatchWebService_PortType getPreFuzzyMatchWebServicePort(java.net.URL portAddress) throws javax.xml.rpc.ServiceException {
        try {
            tw.gov.nia.entryappqueryws.webservice.PreFuzzyMatchWebServiceSoapBindingStub _stub = new tw.gov.nia.entryappqueryws.webservice.PreFuzzyMatchWebServiceSoapBindingStub(portAddress, this);
            _stub.setPortName(getPreFuzzyMatchWebServicePortWSDDServiceName());
            return _stub;
        }
        catch (org.apache.axis.AxisFault e) {
            return null;
        }
    }

    public void setPreFuzzyMatchWebServicePortEndpointAddress(java.lang.String address) {
        PreFuzzyMatchWebServicePort_address = address;
    }

    /**
     * For the given interface, get the stub implementation.
     * If this service has no port for the given interface,
     * then ServiceException is thrown.
     */
    public java.rmi.Remote getPort(Class serviceEndpointInterface) throws javax.xml.rpc.ServiceException {
        try {
            if (tw.gov.nia.entryappqueryws.webservice.PreFuzzyMatchWebService_PortType.class.isAssignableFrom(serviceEndpointInterface)) {
                tw.gov.nia.entryappqueryws.webservice.PreFuzzyMatchWebServiceSoapBindingStub _stub = new tw.gov.nia.entryappqueryws.webservice.PreFuzzyMatchWebServiceSoapBindingStub(new java.net.URL(PreFuzzyMatchWebServicePort_address), this);
                _stub.setPortName(getPreFuzzyMatchWebServicePortWSDDServiceName());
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
        if ("PreFuzzyMatchWebServicePort".equals(inputPortName)) {
            return getPreFuzzyMatchWebServicePort();
        }
        else  {
            java.rmi.Remote _stub = getPort(serviceEndpointInterface);
            ((org.apache.axis.client.Stub) _stub).setPortName(portName);
            return _stub;
        }
    }

    public javax.xml.namespace.QName getServiceName() {
        return new javax.xml.namespace.QName("http://entryappqueryws.nia.gov.tw/webservice", "PreFuzzyMatchWebService");
    }

    private java.util.HashSet ports = null;

    public java.util.Iterator getPorts() {
        if (ports == null) {
            ports = new java.util.HashSet();
            ports.add(new javax.xml.namespace.QName("http://entryappqueryws.nia.gov.tw/webservice", "PreFuzzyMatchWebServicePort"));
        }
        return ports.iterator();
    }

    /**
    * Set the endpoint address for the specified port name.
    */
    public void setEndpointAddress(java.lang.String portName, java.lang.String address) throws javax.xml.rpc.ServiceException {
        
if ("PreFuzzyMatchWebServicePort".equals(portName)) {
            setPreFuzzyMatchWebServicePortEndpointAddress(address);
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
