package tw.gov.nia.entryappqueryws.webservice;

public class AccurateMatchWebServiceProxy implements tw.gov.nia.entryappqueryws.webservice.AccurateMatchWebService_PortType {
  private String _endpoint = null;
  private tw.gov.nia.entryappqueryws.webservice.AccurateMatchWebService_PortType accurateMatchWebService_PortType = null;
  
  public AccurateMatchWebServiceProxy() {
    _initAccurateMatchWebServiceProxy();
  }
  
  public AccurateMatchWebServiceProxy(String endpoint) {
    _endpoint = endpoint;
    _initAccurateMatchWebServiceProxy();
  }
  
  private void _initAccurateMatchWebServiceProxy() {
    try {
      accurateMatchWebService_PortType = (new tw.gov.nia.entryappqueryws.webservice.AccurateMatchWebService_ServiceLocator()).getAccurateMatchWebServicePort();
      if (accurateMatchWebService_PortType != null) {
        if (_endpoint != null)
          ((javax.xml.rpc.Stub)accurateMatchWebService_PortType)._setProperty("javax.xml.rpc.service.endpoint.address", _endpoint);
        else
          _endpoint = (String)((javax.xml.rpc.Stub)accurateMatchWebService_PortType)._getProperty("javax.xml.rpc.service.endpoint.address");
      }
      
    }
    catch (javax.xml.rpc.ServiceException serviceException) {}
  }
  
  public String getEndpoint() {
    return _endpoint;
  }
  
  public void setEndpoint(String endpoint) {
    _endpoint = endpoint;
    if (accurateMatchWebService_PortType != null)
      ((javax.xml.rpc.Stub)accurateMatchWebService_PortType)._setProperty("javax.xml.rpc.service.endpoint.address", _endpoint);
    
  }
  
  public tw.gov.nia.entryappqueryws.webservice.AccurateMatchWebService_PortType getAccurateMatchWebService_PortType() {
    if (accurateMatchWebService_PortType == null)
      _initAccurateMatchWebServiceProxy();
    return accurateMatchWebService_PortType;
  }
  
  public tw.gov.nia.entryappqueryws.webservice.AccurateMatchResp accurateMatch(tw.gov.nia.entryappqueryws.webservice.AccurateMatchReq input) throws java.rmi.RemoteException{
    if (accurateMatchWebService_PortType == null)
      _initAccurateMatchWebServiceProxy();
    return accurateMatchWebService_PortType.accurateMatch(input);
  }
  
  
}