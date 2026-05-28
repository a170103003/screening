package tw.gov.nia.entryappqueryws.webservice;

public class FuzzyMatchWebServiceProxy implements tw.gov.nia.entryappqueryws.webservice.FuzzyMatchWebService_PortType {
  private String _endpoint = null;
  private tw.gov.nia.entryappqueryws.webservice.FuzzyMatchWebService_PortType fuzzyMatchWebService_PortType = null;
  
  public FuzzyMatchWebServiceProxy() {
    _initFuzzyMatchWebServiceProxy();
  }
  
  public FuzzyMatchWebServiceProxy(String endpoint) {
    _endpoint = endpoint;
    _initFuzzyMatchWebServiceProxy();
  }
  
  private void _initFuzzyMatchWebServiceProxy() {
    try {
      fuzzyMatchWebService_PortType = (new tw.gov.nia.entryappqueryws.webservice.FuzzyMatchWebService_ServiceLocator()).getFuzzyMatchWebServicePort();
      if (fuzzyMatchWebService_PortType != null) {
        if (_endpoint != null)
          ((javax.xml.rpc.Stub)fuzzyMatchWebService_PortType)._setProperty("javax.xml.rpc.service.endpoint.address", _endpoint);
        else
          _endpoint = (String)((javax.xml.rpc.Stub)fuzzyMatchWebService_PortType)._getProperty("javax.xml.rpc.service.endpoint.address");
      }
      
    }
    catch (javax.xml.rpc.ServiceException serviceException) {}
  }
  
  public String getEndpoint() {
    return _endpoint;
  }
  
  public void setEndpoint(String endpoint) {
    _endpoint = endpoint;
    if (fuzzyMatchWebService_PortType != null)
      ((javax.xml.rpc.Stub)fuzzyMatchWebService_PortType)._setProperty("javax.xml.rpc.service.endpoint.address", _endpoint);
    
  }
  
  public tw.gov.nia.entryappqueryws.webservice.FuzzyMatchWebService_PortType getFuzzyMatchWebService_PortType() {
    if (fuzzyMatchWebService_PortType == null)
      _initFuzzyMatchWebServiceProxy();
    return fuzzyMatchWebService_PortType;
  }
  
  public tw.gov.nia.entryappqueryws.webservice.FuzzyMatchResp fuzzyMatch(tw.gov.nia.entryappqueryws.webservice.FuzzyMatchReq input) throws java.rmi.RemoteException{
    if (fuzzyMatchWebService_PortType == null)
      _initFuzzyMatchWebServiceProxy();
    return fuzzyMatchWebService_PortType.fuzzyMatch(input);
  }
  
  
}