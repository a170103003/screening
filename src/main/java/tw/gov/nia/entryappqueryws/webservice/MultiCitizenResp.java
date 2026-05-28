package tw.gov.nia.entryappqueryws.webservice;

public class MultiCitizenResp  implements java.io.Serializable {
    private java.lang.String birthDate;

    private java.lang.String chineseName;

    private java.lang.String englishName;

    private java.lang.String gender;

    private java.lang.String nation;

    private java.lang.String passportNo;

    private java.lang.String personId;

    private java.lang.String serialNo;

    public MultiCitizenResp() {
    }

    public MultiCitizenResp(
            java.lang.String birthDate,
            java.lang.String chineseName,
            java.lang.String englishName,
            java.lang.String gender,
            java.lang.String nation,
            java.lang.String passportNo,
            java.lang.String personId,
            java.lang.String serialNo) {
        this.birthDate = birthDate;
        this.chineseName = chineseName;
        this.englishName = englishName;
        this.gender = gender;
        this.nation = nation;
        this.passportNo = passportNo;
        this.personId = personId;
        this.serialNo = serialNo;
    }


    /**
     * Gets the birthDate value for this MultiCitizenResp.
     *
     * @return birthDate
     */
    public java.lang.String getBirthDate() {
        return birthDate;
    }


    /**
     * Sets the birthDate value for this MultiCitizenResp.
     *
     * @param birthDate
     */
    public void setBirthDate(java.lang.String birthDate) {
        this.birthDate = birthDate;
    }


    /**
     * Gets the chineseName value for this MultiCitizenResp.
     *
     * @return chineseName
     */
    public java.lang.String getChineseName() {
        return chineseName;
    }


    /**
     * Sets the chineseName value for this MultiCitizenResp.
     *
     * @param chineseName
     */
    public void setChineseName(java.lang.String chineseName) {
        this.chineseName = chineseName;
    }


    /**
     * Gets the englishName value for this MultiCitizenResp.
     *
     * @return englishName
     */
    public java.lang.String getEnglishName() {
        return englishName;
    }


    /**
     * Sets the englishName value for this MultiCitizenResp.
     *
     * @param englishName
     */
    public void setEnglishName(java.lang.String englishName) {
        this.englishName = englishName;
    }


    /**
     * Gets the gender value for this MultiCitizenResp.
     *
     * @return gender
     */
    public java.lang.String getGender() {
        return gender;
    }


    /**
     * Sets the gender value for this MultiCitizenResp.
     *
     * @param gender
     */
    public void setGender(java.lang.String gender) {
        this.gender = gender;
    }


    /**
     * Gets the nation value for this MultiCitizenResp.
     *
     * @return nation
     */
    public java.lang.String getNation() {
        return nation;
    }


    /**
     * Sets the nation value for this MultiCitizenResp.
     *
     * @param nation
     */
    public void setNation(java.lang.String nation) {
        this.nation = nation;
    }


    /**
     * Gets the passportNo value for this MultiCitizenResp.
     *
     * @return passportNo
     */
    public java.lang.String getPassportNo() {
        return passportNo;
    }


    /**
     * Sets the passportNo value for this MultiCitizenResp.
     *
     * @param passportNo
     */
    public void setPassportNo(java.lang.String passportNo) {
        this.passportNo = passportNo;
    }


    /**
     * Gets the personId value for this MultiCitizenResp.
     *
     * @return personId
     */
    public java.lang.String getPersonId() {
        return personId;
    }


    /**
     * Sets the personId value for this MultiCitizenResp.
     *
     * @param personId
     */
    public void setPersonId(java.lang.String personId) {
        this.personId = personId;
    }


    /**
     * Gets the serialNo value for this MultiCitizenResp.
     *
     * @return serialNo
     */
    public java.lang.String getSerialNo() {
        return serialNo;
    }


    /**
     * Sets the serialNo value for this MultiCitizenResp.
     *
     * @param serialNo
     */
    public void setSerialNo(java.lang.String serialNo) {
        this.serialNo = serialNo;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof MultiCitizenResp)) return false;
        MultiCitizenResp other = (MultiCitizenResp) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true &&
                ((this.birthDate==null && other.getBirthDate()==null) ||
                        (this.birthDate!=null &&
                                this.birthDate.equals(other.getBirthDate()))) &&
                ((this.chineseName==null && other.getChineseName()==null) ||
                        (this.chineseName!=null &&
                                this.chineseName.equals(other.getChineseName()))) &&
                ((this.englishName==null && other.getEnglishName()==null) ||
                        (this.englishName!=null &&
                                this.englishName.equals(other.getEnglishName()))) &&
                ((this.gender==null && other.getGender()==null) ||
                        (this.gender!=null &&
                                this.gender.equals(other.getGender()))) &&
                ((this.nation==null && other.getNation()==null) ||
                        (this.nation!=null &&
                                this.nation.equals(other.getNation()))) &&
                ((this.passportNo==null && other.getPassportNo()==null) ||
                        (this.passportNo!=null &&
                                this.passportNo.equals(other.getPassportNo()))) &&
                ((this.personId==null && other.getPersonId()==null) ||
                        (this.personId!=null &&
                                this.personId.equals(other.getPersonId()))) &&
                ((this.serialNo==null && other.getSerialNo()==null) ||
                        (this.serialNo!=null &&
                                this.serialNo.equals(other.getSerialNo())));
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
        if (getBirthDate() != null) {
            _hashCode += getBirthDate().hashCode();
        }
        if (getChineseName() != null) {
            _hashCode += getChineseName().hashCode();
        }
        if (getEnglishName() != null) {
            _hashCode += getEnglishName().hashCode();
        }
        if (getGender() != null) {
            _hashCode += getGender().hashCode();
        }
        if (getNation() != null) {
            _hashCode += getNation().hashCode();
        }
        if (getPassportNo() != null) {
            _hashCode += getPassportNo().hashCode();
        }
        if (getPersonId() != null) {
            _hashCode += getPersonId().hashCode();
        }
        if (getSerialNo() != null) {
            _hashCode += getSerialNo().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
            new org.apache.axis.description.TypeDesc(MultiCitizenResp.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://entryappqueryws.nia.gov.tw/webservice", "multiCitizenResp"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("birthDate");
        elemField.setXmlName(new javax.xml.namespace.QName("", "birthDate"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("chineseName");
        elemField.setXmlName(new javax.xml.namespace.QName("", "chineseName"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("englishName");
        elemField.setXmlName(new javax.xml.namespace.QName("", "englishName"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("gender");
        elemField.setXmlName(new javax.xml.namespace.QName("", "gender"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("nation");
        elemField.setXmlName(new javax.xml.namespace.QName("", "nation"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("passportNo");
        elemField.setXmlName(new javax.xml.namespace.QName("", "passportNo"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("personId");
        elemField.setXmlName(new javax.xml.namespace.QName("", "personId"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("serialNo");
        elemField.setXmlName(new javax.xml.namespace.QName("", "serialNo"));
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

    @Override
    public String toString() {
        return "MultiCitizenResp [birthDate=" + birthDate + ", chineseName=" + chineseName + ", englishName="
                + englishName + ", gender=" + gender + ", nation=" + nation + ", passportNo=" + passportNo
                + ", personId=" + personId + ", serialNo=" + serialNo + "]";
    }




}
