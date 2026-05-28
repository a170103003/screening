/**
 * ExitCheckReq.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package tw.gov.nia.entryappqueryws.webservice;

public class ExitCheckReq  extends tw.gov.nia.entryappqueryws.webservice.EntryCheckReq  implements java.io.Serializable {
    public ExitCheckReq() {
    }

    public ExitCheckReq(
           java.lang.String arriveAirport,
           java.lang.String dateOfBirth,
           java.lang.String departAirport,
           java.lang.String flightDate,
           java.lang.String flightNo,
           java.lang.Integer gender,
           java.lang.Integer immigrationType,
           java.lang.String mainDocExpiryDate,
           java.lang.String mainDocNo,
           java.lang.String mainDocType,
           java.lang.String nationality,
           java.lang.String passengerChnName,
           java.lang.String passengerEnName,
           java.lang.Integer passengerType,
           java.lang.Integer portNo,
           java.lang.String systemType,
           java.lang.String terminalId,
           java.lang.String terminalIp,
           java.lang.String terminalTime,
           java.lang.String userId,
           java.lang.String pnrRecord) {
        super(
            arriveAirport,
            dateOfBirth,
            departAirport,
            flightDate,
            flightNo,
            gender,
            immigrationType,
            mainDocExpiryDate,
            mainDocNo,
            mainDocType,
            nationality,
            passengerChnName,
            passengerEnName,
            passengerType,
            portNo,
            systemType,
            terminalId,
            terminalIp,
            terminalTime,
            userId,
            pnrRecord);
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof ExitCheckReq)) return false;
        ExitCheckReq other = (ExitCheckReq) obj;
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
        new org.apache.axis.description.TypeDesc(ExitCheckReq.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://entryappqueryws.nia.gov.tw/webservice", "exitCheckReq"));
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
