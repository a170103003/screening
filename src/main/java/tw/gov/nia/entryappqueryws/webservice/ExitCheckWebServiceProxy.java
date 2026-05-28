package tw.gov.nia.entryappqueryws.webservice;

public class ExitCheckWebServiceProxy implements tw.gov.nia.entryappqueryws.webservice.ExitCheckWebService_PortType {
  private String _endpoint = null;
  private tw.gov.nia.entryappqueryws.webservice.ExitCheckWebService_PortType exitCheckWebService_PortType = null;
  
  public ExitCheckWebServiceProxy() {
    _initExitCheckWebServiceProxy();
  }
  
  public ExitCheckWebServiceProxy(String endpoint) {
    _endpoint = endpoint;
    _initExitCheckWebServiceProxy();
  }
  
  private void _initExitCheckWebServiceProxy() {
    try {
      exitCheckWebService_PortType = (new tw.gov.nia.entryappqueryws.webservice.ExitCheckWebService_ServiceLocator()).getExitCheckWebServicePort();
      if (exitCheckWebService_PortType != null) {
        if (_endpoint != null)
          ((javax.xml.rpc.Stub)exitCheckWebService_PortType)._setProperty("javax.xml.rpc.service.endpoint.address", _endpoint);
        else
          _endpoint = (String)((javax.xml.rpc.Stub)exitCheckWebService_PortType)._getProperty("javax.xml.rpc.service.endpoint.address");
      }
      
    }
    catch (javax.xml.rpc.ServiceException serviceException) {}
  }
  
  public String getEndpoint() {
    return _endpoint;
  }
  
  public void setEndpoint(String endpoint) {
    _endpoint = endpoint;
    if (exitCheckWebService_PortType != null)
      ((javax.xml.rpc.Stub)exitCheckWebService_PortType)._setProperty("javax.xml.rpc.service.endpoint.address", _endpoint);
    
  }
  
  public tw.gov.nia.entryappqueryws.webservice.ExitCheckWebService_PortType getExitCheckWebService_PortType() {
    if (exitCheckWebService_PortType == null)
      _initExitCheckWebServiceProxy();
    return exitCheckWebService_PortType;
  }
  
  public tw.gov.nia.entryappqueryws.webservice.ExitCheckResp exitCheckPerson(tw.gov.nia.entryappqueryws.webservice.ExitCheckReq input) throws java.rmi.RemoteException{
    if (exitCheckWebService_PortType == null)
      _initExitCheckWebServiceProxy();
    return exitCheckWebService_PortType.exitCheckPerson(input);
  }
  
  
}