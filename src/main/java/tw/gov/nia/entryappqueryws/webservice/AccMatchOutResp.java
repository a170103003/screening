/**
 * AccMatchOutResp.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package tw.gov.nia.entryappqueryws.webservice;

//public class AccMatchOutResp  extends tw.gov.nia.entryappqueryws.webservice.FuzzyMatchResp  implements java.io.Serializable {
public class AccMatchOutResp implements java.io.Serializable {
    private tw.gov.nia.entryappqueryws.webservice.MultiCitizenResp[] multiCitizens;

    private java.lang.String rcode;

    private tw.gov.nia.entryappqueryws.webservice.RestrainResp[] restrains;

    private java.lang.String result;

    private java.lang.String txn;
    
    public AccMatchOutResp() {
    }

    public AccMatchOutResp(
		tw.gov.nia.entryappqueryws.webservice.MultiCitizenResp[] multiCitizens,
		java.lang.String rcode,
		tw.gov.nia.entryappqueryws.webservice.RestrainResp[] restrains,
		java.lang.String result,
		java.lang.String txn) {
			this.multiCitizens = multiCitizens;
			this.rcode = rcode;
			this.restrains = restrains;
			this.result = result;
			this.txn = txn;
    }

    
    
    
    

    public tw.gov.nia.entryappqueryws.webservice.MultiCitizenResp[] getMultiCitizens() {
        return multiCitizens;
    }
    public void setMultiCitizens(tw.gov.nia.entryappqueryws.webservice.MultiCitizenResp[] multiCitizens) {
        this.multiCitizens = multiCitizens;
    }

    public tw.gov.nia.entryappqueryws.webservice.MultiCitizenResp getMultiCitizens(int i) {
        return this.multiCitizens[i];
    }

    public void setMultiCitizens(int i, tw.gov.nia.entryappqueryws.webservice.MultiCitizenResp _value) {
        this.multiCitizens[i] = _value;
    }

    public java.lang.String getRcode() {
        return rcode;
    }

    public void setRcode(java.lang.String rcode) {
        this.rcode = rcode;
    }

    public tw.gov.nia.entryappqueryws.webservice.RestrainResp[] getRestrains() {
        return restrains;
    }

    public void setRestrains(tw.gov.nia.entryappqueryws.webservice.RestrainResp[] restrains) {
        this.restrains = restrains;
    }

    public tw.gov.nia.entryappqueryws.webservice.RestrainResp getRestrains(int i) {
        return this.restrains[i];
    }

    public void setRestrains(int i, tw.gov.nia.entryappqueryws.webservice.RestrainResp _value) {
        this.restrains[i] = _value;
    }

    public java.lang.String getResult() {
        return result;
    }

    public void setResult(java.lang.String result) {
        this.result = result;
    }

    public java.lang.String getTxn() {
        return txn;
    }

    public void setTxn(java.lang.String txn) {
        this.txn = txn;
    }
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof AccMatchOutResp)) return false;
        AccMatchOutResp other = (AccMatchOutResp) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = super.equals(obj);
        __equalsCalc = null;
        return _equals;
    }

    private boolean __hashCodeCalc = false;
    public synchronized int hashCode() {
        if (__hashCodeCalc) {
            return 0;
        }
        __hashCodeCalc = true;
        int _hashCode = super.hashCode();
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(AccMatchOutResp.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://entryappqueryws.nia.gov.tw/webservice", "accMatchOutResp"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("multiCitizens");
        elemField.setXmlName(new javax.xml.namespace.QName("", "multiCitizens"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://entryappqueryws.nia.gov.tw/webservice", "multiCitizenResp"));
        elemField.setMinOccurs(0);
        elemField.setNillable(true);
        elemField.setMaxOccursUnbounded(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("rcode");
        elemField.setXmlName(new javax.xml.namespace.QName("", "rcode"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("restrains");
        elemField.setXmlName(new javax.xml.namespace.QName("", "restrains"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://entryappqueryws.nia.gov.tw/webservice", "restrainResp"));
        elemField.setMinOccurs(0);
        elemField.setNillable(true);
        elemField.setMaxOccursUnbounded(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("result");
        elemField.setXmlName(new javax.xml.namespace.QName("", "result"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("txn");
        elemField.setXmlName(new javax.xml.namespace.QName("", "txn"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
    }

    /**
     * Return type metadata object
     */
    public static org.apache.axis.description.TypeDesc getTypeDesc() {
        return typeDesc;
    }

    /**
     * Get Custom Serializer
     */
    public static org.apache.axis.encoding.Serializer getSerializer(
           java.lang.String mechType, 
           java.lang.Class _javaType,  
           javax.xml.namespace.QName _xmlType) {
        return 
          new  org.apache.axis.encoding.ser.BeanSerializer(
            _javaType, _xmlType, typeDesc);
    }

    /**
     * Get Custom Deserializer
     */
    public static org.apache.axis.encoding.Deserializer getDeserializer(
           java.lang.String mechType, 
           java.lang.Class _javaType,  
           javax.xml.namespace.QName _xmlType) {
        return 
          new  org.apache.axis.encoding.ser.BeanDeserializer(
            _javaType, _xmlType, typeDesc);
    }

}
