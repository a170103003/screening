package tw.gov.nia.entryappqueryws.webservice;

public class AccMatchOutWebServiceProxy implements tw.gov.nia.entryappqueryws.webservice.AccMatchOutWebService_PortType {
  private String _endpoint = null;
  private tw.gov.nia.entryappqueryws.webservice.AccMatchOutWebService_PortType accMatchOutWebService_PortType = null;
  
  public AccMatchOutWebServiceProxy() {
    _initAccMatchOutWebServiceProxy();
  }
  
  public AccMatchOutWebServiceProxy(String endpoint) {
    _endpoint = endpoint;
    _initAccMatchOutWebServiceProxy();
  }
  
  private void _initAccMatchOutWebServiceProxy() {
    try {
      accMatchOutWebService_PortType = (new tw.gov.nia.entryappqueryws.webservice.AccMatchOutWebService_ServiceLocator()).getAccMatchOutWebServicePort();
      if (accMatchOutWebService_PortType != null) {
        if (_endpoint != null)
          ((javax.xml.rpc.Stub)accMatchOutWebService_PortType)._setProperty("javax.xml.rpc.service.endpoint.address", _endpoint);
        else
          _endpoint = (String)((javax.xml.rpc.Stub)accMatchOutWebService_PortType)._getProperty("javax.xml.rpc.service.endpoint.address");
      }
      
    }
    catch (javax.xml.rpc.ServiceException serviceException) {}
  }
  
  public String getEndpoint() {
    return _endpoint;
  }
  
  public void setEndpoint(String endpoint) {
    _endpoint = endpoint;
    if (accMatchOutWebService_PortType != null)
      ((javax.xml.rpc.Stub)accMatchOutWebService_PortType)._setProperty("javax.xml.rpc.service.endpoint.address", _endpoint);
    
  }
  
  public tw.gov.nia.entryappqueryws.webservice.AccMatchOutWebService_PortType getAccMatchOutWebService_PortType() {
    if (accMatchOutWebService_PortType == null)
      _initAccMatchOutWebServiceProxy();
    return accMatchOutWebService_PortType;
  }
  
  public tw.gov.nia.entryappqueryws.webservice.AccMatchOutResp accurateMatch(tw.gov.nia.entryappqueryws.webservice.AccMatchOutReq input) throws java.rmi.RemoteException{
    if (accMatchOutWebService_PortType == null)
      _initAccMatchOutWebServiceProxy();
    return accMatchOutWebService_PortType.accurateMatch(input);
  }
  
  
}