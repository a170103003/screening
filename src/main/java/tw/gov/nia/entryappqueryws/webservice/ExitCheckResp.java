/**
 * ExitCheckResp.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package tw.gov.nia.entryappqueryws.webservice;

public class ExitCheckResp  extends tw.gov.nia.entryappqueryws.webservice.EntryCheckResp  implements java.io.Serializable {
    public ExitCheckResp() {
    }

    public ExitCheckResp(
           java.lang.String applicantType,
           java.lang.String birthDate,
           java.lang.String chineseName,
           java.lang.String englishName,
           java.lang.String firstReceiveNo,
           java.lang.String gender,
           java.lang.String mainlandIdNo,
           java.lang.Integer nation,
           java.lang.String overseaIdNo,
           java.lang.String passengerId,
           java.lang.String passportNo,
           java.lang.String personId,
           java.lang.String rcode,
           java.lang.String residentIdNo,
           java.lang.String result,
           java.lang.String txn) {
        super(
            applicantType,
            birthDate,
            chineseName,
            englishName,
            firstReceiveNo,
            gender,
            mainlandIdNo,
            nation,
            overseaIdNo,
            passengerId,
            passportNo,
            personId,
            rcode,
            residentIdNo,
            result,
            txn);
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof ExitCheckResp)) return false;
        ExitCheckResp other = (ExitCheckResp) obj;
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
        new org.apache.axis.description.TypeDesc(ExitCheckResp.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://entryappqueryws.nia.gov.tw/webservice", "exitCheckResp"));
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
