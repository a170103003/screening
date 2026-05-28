/**
 * TxnNiaCheckReq.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package tw.gov.nia.entryappqueryws.webservice;

public class TxnNiaCheckReq  extends tw.gov.nia.entryappqueryws.webservice.NiaCheckReq  implements java.io.Serializable {
    private java.lang.String txn;

    public TxnNiaCheckReq() {
    }

    public TxnNiaCheckReq(
           java.lang.String dateOfBirth,
           java.lang.String flightDate,
           java.lang.String flightNo,
           java.lang.Integer gender,
           java.lang.Integer immigrateType,
           java.lang.String nationality,
           java.lang.String passengerChnName,
           java.lang.String passengerEnName,
           java.lang.String passportNo,
           java.lang.String permitNo,
           java.lang.String personId,
           java.lang.String portNo,
           java.lang.String txn) {
        super(
            dateOfBirth,
            flightDate,
            flightNo,
            gender,
            immigrateType,
            nationality,
            passengerChnName,
            passengerEnName,
            passportNo,
            permitNo,
            personId,
            portNo);
        this.txn = txn;
    }


    /**
     * Gets the txn value for this TxnNiaCheckReq.
     * 
     * @return txn
     */
    public java.lang.String getTxn() {
        return txn;
    }


    /**
     * Sets the txn value for this TxnNiaCheckReq.
     * 
     * @param txn
     */
    public void setTxn(java.lang.String txn) {
        this.txn = txn;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof TxnNiaCheckReq)) return false;
        TxnNiaCheckReq other = (TxnNiaCheckReq) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = super.equals(obj) && 
            ((this.txn==null && other.getTxn()==null) || 
             (this.txn!=null &&
              this.txn.equals(other.getTxn())));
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
        if (getTxn() != null) {
            _hashCode += getTxn().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(TxnNiaCheckReq.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://entryappqueryws.nia.gov.tw/webservice", "txnNiaCheckReq"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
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
