package tw.gov.nia.entryappqueryws.webservice;

public class FzMatchOutWebServiceProxy implements tw.gov.nia.entryappqueryws.webservice.FzMatchOutWebService_PortType {
  private String _endpoint = null;
  private tw.gov.nia.entryappqueryws.webservice.FzMatchOutWebService_PortType fzMatchOutWebService_PortType = null;
  
  public FzMatchOutWebServiceProxy() {
    _initFzMatchOutWebServiceProxy();
  }
  
  public FzMatchOutWebServiceProxy(String endpoint) {
    _endpoint = endpoint;
    _initFzMatchOutWebServiceProxy();
  }
  
  private void _initFzMatchOutWebServiceProxy() {
    try {
      fzMatchOutWebService_PortType = (new tw.gov.nia.entryappqueryws.webservice.FzMatchOutWebService_ServiceLocator()).getFzMatchOutWebServicePort();
      if (fzMatchOutWebService_PortType != null) {
        if (_endpoint != null)
          ((javax.xml.rpc.Stub)fzMatchOutWebService_PortType)._setProperty("javax.xml.rpc.service.endpoint.address", _endpoint);
        else
          _endpoint = (String)((javax.xml.rpc.Stub)fzMatchOutWebService_PortType)._getProperty("javax.xml.rpc.service.endpoint.address");
      }
      
    }
    catch (javax.xml.rpc.ServiceException serviceException) {}
  }
  
  public String getEndpoint() {
    return _endpoint;
  }
  
  public void setEndpoint(String endpoint) {
    _endpoint = endpoint;
    if (fzMatchOutWebService_PortType != null)
      ((javax.xml.rpc.Stub)fzMatchOutWebService_PortType)._setProperty("javax.xml.rpc.service.endpoint.address", _endpoint);
    
  }
  
  public tw.gov.nia.entryappqueryws.webservice.FzMatchOutWebService_PortType getFzMatchOutWebService_PortType() {
    if (fzMatchOutWebService_PortType == null)
      _initFzMatchOutWebServiceProxy();
    return fzMatchOutWebService_PortType;
  }
  
  public tw.gov.nia.entryappqueryws.webservice.FzMatchOutResp fuzzyMatch(tw.gov.nia.entryappqueryws.webservice.FzMatchOutReq input) throws java.rmi.RemoteException{
    if (fzMatchOutWebService_PortType == null)
      _initFzMatchOutWebServiceProxy();
    return fzMatchOutWebService_PortType.fuzzyMatch(input);
  }
  
  
}