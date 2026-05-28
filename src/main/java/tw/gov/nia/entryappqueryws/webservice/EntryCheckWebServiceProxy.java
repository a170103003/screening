package tw.gov.nia.entryappqueryws.webservice;

public class EntryCheckWebServiceProxy implements tw.gov.nia.entryappqueryws.webservice.EntryCheckWebService_PortType {
  private String _endpoint = null;
  private tw.gov.nia.entryappqueryws.webservice.EntryCheckWebService_PortType entryCheckWebService_PortType = null;
  
  public EntryCheckWebServiceProxy() {
    _initEntryCheckWebServiceProxy();
  }
  
  public EntryCheckWebServiceProxy(String endpoint) {
    _endpoint = endpoint;
    _initEntryCheckWebServiceProxy();
  }
  
  private void _initEntryCheckWebServiceProxy() {
    try {
      entryCheckWebService_PortType = (new tw.gov.nia.entryappqueryws.webservice.EntryCheckWebService_ServiceLocator()).getEntryCheckWebServicePort();
      if (entryCheckWebService_PortType != null) {
        if (_endpoint != null)
          ((javax.xml.rpc.Stub)entryCheckWebService_PortType)._setProperty("javax.xml.rpc.service.endpoint.address", _endpoint);
        else
          _endpoint = (String)((javax.xml.rpc.Stub)entryCheckWebService_PortType)._getProperty("javax.xml.rpc.service.endpoint.address");
      }
      
    }
    catch (javax.xml.rpc.ServiceException serviceException) {}
  }
  
  public String getEndpoint() {
    return _endpoint;
  }
  
  public void setEndpoint(String endpoint) {
    _endpoint = endpoint;
    if (entryCheckWebService_PortType != null)
      ((javax.xml.rpc.Stub)entryCheckWebService_PortType)._setProperty("javax.xml.rpc.service.endpoint.address", _endpoint);
    
  }
  
  public tw.gov.nia.entryappqueryws.webservice.EntryCheckWebService_PortType getEntryCheckWebService_PortType() {
    if (entryCheckWebService_PortType == null)
      _initEntryCheckWebServiceProxy();
    return entryCheckWebService_PortType;
  }
  
  public tw.gov.nia.entryappqueryws.webservice.EntryCheckResp entryCheckPerson(tw.gov.nia.entryappqueryws.webservice.EntryCheckReq input) throws java.rmi.RemoteException{
    if (entryCheckWebService_PortType == null)
      _initEntryCheckWebServiceProxy();
    return entryCheckWebService_PortType.entryCheckPerson(input);
  }
  
  
}