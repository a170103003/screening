/**
 * AccurateMatchWebService_ServiceLocator.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package tw.gov.nia.entryappqueryws.webservice;

public class AccurateMatchWebService_ServiceLocator extends org.apache.axis.client.Service implements tw.gov.nia.entryappqueryws.webservice.AccurateMatchWebService_Service {

    public AccurateMatchWebService_ServiceLocator() {
    }


    public AccurateMatchWebService_ServiceLocator(org.apache.axis.EngineConfiguration config) {
        super(config);
    }

    public AccurateMatchWebService_ServiceLocator(java.lang.String wsdlLoc, javax.xml.namespace.QName sName) throws javax.xml.rpc.ServiceException {
        super(wsdlLoc, sName);
    }

    // Use to get a proxy class for AccurateMatchWebServicePort
    private java.lang.String AccurateMatchWebServicePort_address = "http://entry-app/entryappqueryws/AccurateMatchWebService";

    public java.lang.String getAccurateMatchWebServicePortAddress() {
        return AccurateMatchWebServicePort_address;
    }

    // The WSDD service name defaults to the port name.
    private java.lang.String AccurateMatchWebServicePortWSDDServiceName = "AccurateMatchWebServicePort";

    public java.lang.String getAccurateMatchWebServicePortWSDDServiceName() {
        return AccurateMatchWebServicePortWSDDServiceName;
    }

    public void setAccurateMatchWebServicePortWSDDServiceName(java.lang.String name) {
        AccurateMatchWebServicePortWSDDServiceName = name;
    }

    public tw.gov.nia.entryappqueryws.webservice.AccurateMatchWebService_PortType getAccurateMatchWebServicePort() throws javax.xml.rpc.ServiceException {
       java.net.URL endpoint;
        try {
            endpoint = new java.net.URL(AccurateMatchWebServicePort_address);
        }
        catch (java.net.MalformedURLException e) {
            throw new javax.xml.rpc.ServiceException(e);
        }
        return getAccurateMatchWebServicePort(endpoint);
    }

    public tw.gov.nia.entryappqueryws.webservice.AccurateMatchWebService_PortType getAccurateMatchWebServicePort(java.net.URL portAddress) throws javax.xml.rpc.ServiceException {
        try {
            tw.gov.nia.entryappqueryws.webservice.AccurateMatchWebServiceSoapBindingStub _stub = new tw.gov.nia.entryappqueryws.webservice.AccurateMatchWebServiceSoapBindingStub(portAddress, this);
            _stub.setPortName(getAccurateMatchWebServicePortWSDDServiceName());
            return _stub;
        }
        catch (org.apache.axis.AxisFault e) {
            return null;
        }
    }

    public void setAccurateMatchWebServicePortEndpointAddress(java.lang.String address) {
        AccurateMatchWebServicePort_address = address;
    }

    /**
     * For the given interface, get the stub implementation.
     * If this service has no port for the given interface,
     * then ServiceException is thrown.
     */
    public java.rmi.Remote getPort(Class serviceEndpointInterface) throws javax.xml.rpc.ServiceException {
        try {
            if (tw.gov.nia.entryappqueryws.webservice.AccurateMatchWebService_PortType.class.isAssignableFrom(serviceEndpointInterface)) {
                tw.gov.nia.entryappqueryws.webservice.AccurateMatchWebServiceSoapBindingStub _stub = new tw.gov.nia.entryappqueryws.webservice.AccurateMatchWebServiceSoapBindingStub(new java.net.URL(AccurateMatchWebServicePort_address), this);
                _stub.setPortName(getAccurateMatchWebServicePortWSDDServiceName());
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
        if ("AccurateMatchWebServicePort".equals(inputPortName)) {
            return getAccurateMatchWebServicePort();
        }
        else  {
            java.rmi.Remote _stub = getPort(serviceEndpointInterface);
            ((org.apache.axis.client.Stub) _stub).setPortName(portName);
            return _stub;
        }
    }

    public javax.xml.namespace.QName getServiceName() {
        return new javax.xml.namespace.QName("http://entryappqueryws.nia.gov.tw/webservice", "AccurateMatchWebService");
    }

    private java.util.HashSet ports = null;

    public java.util.Iterator getPorts() {
        if (ports == null) {
            ports = new java.util.HashSet();
            ports.add(new javax.xml.namespace.QName("http://entryappqueryws.nia.gov.tw/webservice", "AccurateMatchWebServicePort"));
        }
        return ports.iterator();
    }

    /**
    * Set the endpoint address for the specified port name.
    */
    public void setEndpointAddress(java.lang.String portName, java.lang.String address) throws javax.xml.rpc.ServiceException {
        
if ("AccurateMatchWebServicePort".equals(portName)) {
            setAccurateMatchWebServicePortEndpointAddress(address);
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
