/**
 * FuzzyMatchWebService_ServiceLocator.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package tw.gov.nia.entryappqueryws.webservice;

public class FuzzyMatchWebService_ServiceLocator extends org.apache.axis.client.Service implements tw.gov.nia.entryappqueryws.webservice.FuzzyMatchWebService_Service {

    public FuzzyMatchWebService_ServiceLocator() {
    }


    public FuzzyMatchWebService_ServiceLocator(org.apache.axis.EngineConfiguration config) {
        super(config);
    }

    public FuzzyMatchWebService_ServiceLocator(java.lang.String wsdlLoc, javax.xml.namespace.QName sName) throws javax.xml.rpc.ServiceException {
        super(wsdlLoc, sName);
    }

    // Use to get a proxy class for FuzzyMatchWebServicePort
    private java.lang.String FuzzyMatchWebServicePort_address = "http://entry-app/entryappqueryws/FuzzyMatchWebService";

    public java.lang.String getFuzzyMatchWebServicePortAddress() {
        return FuzzyMatchWebServicePort_address;
    }

    // The WSDD service name defaults to the port name.
    private java.lang.String FuzzyMatchWebServicePortWSDDServiceName = "FuzzyMatchWebServicePort";

    public java.lang.String getFuzzyMatchWebServicePortWSDDServiceName() {
        return FuzzyMatchWebServicePortWSDDServiceName;
    }

    public void setFuzzyMatchWebServicePortWSDDServiceName(java.lang.String name) {
        FuzzyMatchWebServicePortWSDDServiceName = name;
    }

    public tw.gov.nia.entryappqueryws.webservice.FuzzyMatchWebService_PortType getFuzzyMatchWebServicePort() throws javax.xml.rpc.ServiceException {
       java.net.URL endpoint;
        try {
            endpoint = new java.net.URL(FuzzyMatchWebServicePort_address);
        }
        catch (java.net.MalformedURLException e) {
            throw new javax.xml.rpc.ServiceException(e);
        }
        return getFuzzyMatchWebServicePort(endpoint);
    }

    public tw.gov.nia.entryappqueryws.webservice.FuzzyMatchWebService_PortType getFuzzyMatchWebServicePort(java.net.URL portAddress) throws javax.xml.rpc.ServiceException {
        try {
            tw.gov.nia.entryappqueryws.webservice.FuzzyMatchWebServiceSoapBindingStub _stub = new tw.gov.nia.entryappqueryws.webservice.FuzzyMatchWebServiceSoapBindingStub(portAddress, this);
            _stub.setPortName(getFuzzyMatchWebServicePortWSDDServiceName());
            return _stub;
        }
        catch (org.apache.axis.AxisFault e) {
            return null;
        }
    }

    public void setFuzzyMatchWebServicePortEndpointAddress(java.lang.String address) {
        FuzzyMatchWebServicePort_address = address;
    }

    /**
     * For the given interface, get the stub implementation.
     * If this service has no port for the given interface,
     * then ServiceException is thrown.
     */
    public java.rmi.Remote getPort(Class serviceEndpointInterface) throws javax.xml.rpc.ServiceException {
        try {
            if (tw.gov.nia.entryappqueryws.webservice.FuzzyMatchWebService_PortType.class.isAssignableFrom(serviceEndpointInterface)) {
                tw.gov.nia.entryappqueryws.webservice.FuzzyMatchWebServiceSoapBindingStub _stub = new tw.gov.nia.entryappqueryws.webservice.FuzzyMatchWebServiceSoapBindingStub(new java.net.URL(FuzzyMatchWebServicePort_address), this);
                _stub.setPortName(getFuzzyMatchWebServicePortWSDDServiceName());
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
        if ("FuzzyMatchWebServicePort".equals(inputPortName)) {
            return getFuzzyMatchWebServicePort();
        }
        else  {
            java.rmi.Remote _stub = getPort(serviceEndpointInterface);
            ((org.apache.axis.client.Stub) _stub).setPortName(portName);
            return _stub;
        }
    }

    public javax.xml.namespace.QName getServiceName() {
        return new javax.xml.namespace.QName("http://entryappqueryws.nia.gov.tw/webservice", "FuzzyMatchWebService");
    }

    private java.util.HashSet ports = null;

    public java.util.Iterator getPorts() {
        if (ports == null) {
            ports = new java.util.HashSet();
            ports.add(new javax.xml.namespace.QName("http://entryappqueryws.nia.gov.tw/webservice", "FuzzyMatchWebServicePort"));
        }
        return ports.iterator();
    }

    /**
    * Set the endpoint address for the specified port name.
    */
    public void setEndpointAddress(java.lang.String portName, java.lang.String address) throws javax.xml.rpc.ServiceException {
        
if ("FuzzyMatchWebServicePort".equals(portName)) {
            setFuzzyMatchWebServicePortEndpointAddress(address);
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
