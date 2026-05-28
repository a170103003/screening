package tw.gov.nia.entryappqueryws.webservice;

public class EchoWebServiceProxy implements tw.gov.nia.entryappqueryws.webservice.EchoWebService_PortType {
  private String _endpoint = null;
  private tw.gov.nia.entryappqueryws.webservice.EchoWebService_PortType echoWebService_PortType = null;
  
  public EchoWebServiceProxy() {
    _initEchoWebServiceProxy();
  }
  
  public EchoWebServiceProxy(String endpoint) {
    _endpoint = endpoint;
    _initEchoWebServiceProxy();
  }
  
  private void _initEchoWebServiceProxy() {
    try {
      echoWebService_PortType = (new tw.gov.nia.entryappqueryws.webservice.EchoWebService_ServiceLocator()).getEchoWebServicePort();
      if (echoWebService_PortType != null) {
        if (_endpoint != null)
          ((javax.xml.rpc.Stub)echoWebService_PortType)._setProperty("javax.xml.rpc.service.endpoint.address", _endpoint);
        else
          _endpoint = (String)((javax.xml.rpc.Stub)echoWebService_PortType)._getProperty("javax.xml.rpc.service.endpoint.address");
      }
      
    }
    catch (javax.xml.rpc.ServiceException serviceException) {}
  }
  
  public String getEndpoint() {
    return _endpoint;
  }
  
  public void setEndpoint(String endpoint) {
    _endpoint = endpoint;
    if (echoWebService_PortType != null)
      ((javax.xml.rpc.Stub)echoWebService_PortType)._setProperty("javax.xml.rpc.service.endpoint.address", _endpoint);
    
  }
  
  public tw.gov.nia.entryappqueryws.webservice.EchoWebService_PortType getEchoWebService_PortType() {
    if (echoWebService_PortType == null)
      _initEchoWebServiceProxy();
    return echoWebService_PortType;
  }
  
  public java.lang.String echo(java.lang.String input) throws java.rmi.RemoteException{
    if (echoWebService_PortType == null)
      _initEchoWebServiceProxy();
    return echoWebService_PortType.echo(input);
  }
  
  
}