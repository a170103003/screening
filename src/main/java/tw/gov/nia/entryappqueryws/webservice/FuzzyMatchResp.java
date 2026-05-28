/**
 * FuzzyMatchResp.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package tw.gov.nia.entryappqueryws.webservice;

public class FuzzyMatchResp  implements java.io.Serializable {
	private tw.gov.nia.entryappqueryws.webservice.MultiCitizenResp[] multiCitizens;
	
    private java.lang.String rcode;

    private tw.gov.nia.entryappqueryws.webservice.RestrainResp[] restrains;

    private java.lang.String result;

    private java.lang.String txn;

    public FuzzyMatchResp() {
    }

    public FuzzyMatchResp(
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
    /**
     * Gets the rcode value for this FuzzyMatchResp.
     * 
     * @return rcode
     */
    public java.lang.String getRcode() {
        return rcode;
    }


    /**
     * Sets the rcode value for this FuzzyMatchResp.
     * 
     * @param rcode
     */
    public void setRcode(java.lang.String rcode) {
        this.rcode = rcode;
    }


    /**
     * Gets the restrains value for this FuzzyMatchResp.
     * 
     * @return restrains
     */
    public tw.gov.nia.entryappqueryws.webservice.RestrainResp[] getRestrains() {
        return restrains;
    }


    /**
     * Sets the restrains value for this FuzzyMatchResp.
     * 
     * @param restrains
     */
    public void setRestrains(tw.gov.nia.entryappqueryws.webservice.RestrainResp[] restrains) {
        this.restrains = restrains;
    }

    public tw.gov.nia.entryappqueryws.webservice.RestrainResp getRestrains(int i) {
        return this.restrains[i];
    }

    public void setRestrains(int i, tw.gov.nia.entryappqueryws.webservice.RestrainResp _value) {
        this.restrains[i] = _value;
    }


    /**
     * Gets the result value for this FuzzyMatchResp.
     * 
     * @return result
     */
    public java.lang.String getResult() {
        return result;
    }


    /**
     * Sets the result value for this FuzzyMatchResp.
     * 
     * @param result
     */
    public void setResult(java.lang.String result) {
        this.result = result;
    }


    /**
     * Gets the txn value for this FuzzyMatchResp.
     * 
     * @return txn
     */
    public java.lang.String getTxn() {
        return txn;
    }


    /**
     * Sets the txn value for this FuzzyMatchResp.
     * 
     * @param txn
     */
    public void setTxn(java.lang.String txn) {
        this.txn = txn;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof FuzzyMatchResp)) return false;
        FuzzyMatchResp other = (FuzzyMatchResp) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true &&
                ((this.multiCitizens==null && other.getMultiCitizens()==null) ||
                        (this.multiCitizens!=null &&
                                java.util.Arrays.equals(this.multiCitizens, other.getMultiCitizens()))) &&
                ((this.rcode==null && other.getRcode()==null) ||
                        (this.rcode!=null &&
                                this.rcode.equals(other.getRcode()))) &&
                ((this.restrains==null && other.getRestrains()==null) ||
                        (this.restrains!=null &&
                                java.util.Arrays.equals(this.restrains, other.getRestrains()))) &&
                ((this.result==null && other.getResult()==null) ||
                        (this.result!=null &&
                                this.result.equals(other.getResult()))) &&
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
        int _hashCode = 1;
        if (getMultiCitizens() != null) {
            for (int i=0;
                 i<java.lang.reflect.Array.getLength(getMultiCitizens());
                 i++) {
                java.lang.Object obj = java.lang.reflect.Array.get(getMultiCitizens(), i);
                if (obj != null &&
                        !obj.getClass().isArray()) {
                    _hashCode += obj.hashCode();
                }
            }
        }
        if (getRcode() != null) {
            _hashCode += getRcode().hashCode();
        }
        if (getRestrains() != null) {
            for (int i=0;
                 i<java.lang.reflect.Array.getLength(getRestrains());
                 i++) {
                java.lang.Object obj = java.lang.reflect.Array.get(getRestrains(), i);
                if (obj != null &&
                        !obj.getClass().isArray()) {
                    _hashCode += obj.hashCode();
                }
            }
        }
        if (getResult() != null) {
            _hashCode += getResult().hashCode();
        }
        if (getTxn() != null) {
            _hashCode += getTxn().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(FuzzyMatchResp.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://entryappqueryws.nia.gov.tw/webservice", "fuzzyMatchResp"));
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
