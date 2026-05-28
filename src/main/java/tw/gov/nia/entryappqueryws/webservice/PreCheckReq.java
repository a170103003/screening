package tw.gov.nia.entryappqueryws.webservice;

public class PreCheckReq  implements java.io.Serializable {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	private java.lang.String arriveAirport;

	//郵輪專案 入出境註記.  Y:原船入出  , N:非原船入出
    private java.lang.String cruiseGroup;

    private java.lang.String dateOfBirth;

    private java.lang.String departAirport;

    private java.lang.String flightDate;

    private java.lang.String flightNo;

    private java.lang.Integer gender;

    private java.lang.Integer immigrationType;

    private java.lang.String mainDocExpiryDate;

    private java.lang.String mainDocNo;

    private java.lang.String mainDocType;

    private java.lang.String nationality;

    private java.lang.String passengerChnName;

    private java.lang.String passengerEnName;

    private java.lang.Integer passengerType;

    private java.lang.String pnrRecord;

    private java.lang.Integer portNo;

    private java.lang.String systemType;

    private java.lang.String terminalId;

    private java.lang.String terminalIp;

    private java.lang.String terminalTime;

    private java.lang.String userId;

    public PreCheckReq() {
    }

    public PreCheckReq(
           java.lang.String arriveAirport,
           java.lang.String cruiseGroup,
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
           java.lang.String pnrRecord,
           java.lang.Integer portNo,
           java.lang.String systemType,
           java.lang.String terminalId,
           java.lang.String terminalIp,
           java.lang.String terminalTime,
           java.lang.String userId) {
           this.arriveAirport = arriveAirport;
           this.cruiseGroup = cruiseGroup;
           this.dateOfBirth = dateOfBirth;
           this.departAirport = departAirport;
           this.flightDate = flightDate;
           this.flightNo = flightNo;
           this.gender = gender;
           this.immigrationType = immigrationType;
           this.mainDocExpiryDate = mainDocExpiryDate;
           this.mainDocNo = mainDocNo;
           this.mainDocType = mainDocType;
           this.nationality = nationality;
           this.passengerChnName = passengerChnName;
           this.passengerEnName = passengerEnName;
           this.passengerType = passengerType;
           this.pnrRecord = pnrRecord;
           this.portNo = portNo;
           this.systemType = systemType;
           this.terminalId = terminalId;
           this.terminalIp = terminalIp;
           this.terminalTime = terminalTime;
           this.userId = userId;
    }


    /**
     * Gets the arriveAirport value for this PreCheckReq.
     * 
     * @return arriveAirport
     */
    public java.lang.String getArriveAirport() {
        return arriveAirport;
    }


    /**
     * Sets the arriveAirport value for this PreCheckReq.
     * 
     * @param arriveAirport
     */
    public void setArriveAirport(java.lang.String arriveAirport) {
        this.arriveAirport = arriveAirport;
    }


    /**
     * Gets the cruiseGroup value for this PreCheckReq.
     * 
     * @return cruiseGroup
     */
    public java.lang.String getCruiseGroup() {
        return cruiseGroup;
    }


    /**
     * Sets the cruiseGroup value for this PreCheckReq.
     * 
     * @param cruiseGroup
     */
    public void setCruiseGroup(java.lang.String cruiseGroup) {
        this.cruiseGroup = cruiseGroup;
    }


    /**
     * Gets the dateOfBirth value for this PreCheckReq.
     * 
     * @return dateOfBirth
     */
    public java.lang.String getDateOfBirth() {
        return dateOfBirth;
    }


    /**
     * Sets the dateOfBirth value for this PreCheckReq.
     * 
     * @param dateOfBirth
     */
    public void setDateOfBirth(java.lang.String dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }


    /**
     * Gets the departAirport value for this PreCheckReq.
     * 
     * @return departAirport
     */
    public java.lang.String getDepartAirport() {
        return departAirport;
    }


    /**
     * Sets the departAirport value for this PreCheckReq.
     * 
     * @param departAirport
     */
    public void setDepartAirport(java.lang.String departAirport) {
        this.departAirport = departAirport;
    }


    /**
     * Gets the flightDate value for this PreCheckReq.
     * 
     * @return flightDate
     */
    public java.lang.String getFlightDate() {
        return flightDate;
    }


    /**
     * Sets the flightDate value for this PreCheckReq.
     * 
     * @param flightDate
     */
    public void setFlightDate(java.lang.String flightDate) {
        this.flightDate = flightDate;
    }


    /**
     * Gets the flightNo value for this PreCheckReq.
     * 
     * @return flightNo
     */
    public java.lang.String getFlightNo() {
        return flightNo;
    }


    /**
     * Sets the flightNo value for this PreCheckReq.
     * 
     * @param flightNo
     */
    public void setFlightNo(java.lang.String flightNo) {
        this.flightNo = flightNo;
    }


    /**
     * Gets the gender value for this PreCheckReq.
     * 
     * @return gender
     */
    public java.lang.Integer getGender() {
        return gender;
    }


    /**
     * Sets the gender value for this PreCheckReq.
     * 
     * @param gender
     */
    public void setGender(java.lang.Integer gender) {
        this.gender = gender;
    }


    /**
     * Gets the immigrationType value for this PreCheckReq.
     * 
     * @return immigrationType
     */
    public java.lang.Integer getImmigrationType() {
        return immigrationType;
    }


    /**
     * Sets the immigrationType value for this PreCheckReq.
     * 
     * @param immigrationType
     */
    public void setImmigrationType(java.lang.Integer immigrationType) {
        this.immigrationType = immigrationType;
    }


    /**
     * Gets the mainDocExpiryDate value for this PreCheckReq.
     * 
     * @return mainDocExpiryDate
     */
    public java.lang.String getMainDocExpiryDate() {
        return mainDocExpiryDate;
    }


    /**
     * Sets the mainDocExpiryDate value for this PreCheckReq.
     * 
     * @param mainDocExpiryDate
     */
    public void setMainDocExpiryDate(java.lang.String mainDocExpiryDate) {
        this.mainDocExpiryDate = mainDocExpiryDate;
    }


    /**
     * Gets the mainDocNo value for this PreCheckReq.
     * 
     * @return mainDocNo
     */
    public java.lang.String getMainDocNo() {
        return mainDocNo;
    }


    /**
     * Sets the mainDocNo value for this PreCheckReq.
     * 
     * @param mainDocNo
     */
    public void setMainDocNo(java.lang.String mainDocNo) {
        this.mainDocNo = mainDocNo;
    }


    /**
     * Gets the mainDocType value for this PreCheckReq.
     * 
     * @return mainDocType
     */
    public java.lang.String getMainDocType() {
        return mainDocType;
    }


    /**
     * Sets the mainDocType value for this PreCheckReq.
     * 
     * @param mainDocType
     */
    public void setMainDocType(java.lang.String mainDocType) {
        this.mainDocType = mainDocType;
    }


    /**
     * Gets the nationality value for this PreCheckReq.
     * 
     * @return nationality
     */
    public java.lang.String getNationality() {
        return nationality;
    }


    /**
     * Sets the nationality value for this PreCheckReq.
     * 
     * @param nationality
     */
    public void setNationality(java.lang.String nationality) {
        this.nationality = nationality;
    }


    /**
     * Gets the passengerChnName value for this PreCheckReq.
     * 
     * @return passengerChnName
     */
    public java.lang.String getPassengerChnName() {
        return passengerChnName;
    }


    /**
     * Sets the passengerChnName value for this PreCheckReq.
     * 
     * @param passengerChnName
     */
    public void setPassengerChnName(java.lang.String passengerChnName) {
        this.passengerChnName = passengerChnName;
    }


    /**
     * Gets the passengerEnName value for this PreCheckReq.
     * 
     * @return passengerEnName
     */
    public java.lang.String getPassengerEnName() {
        return passengerEnName;
    }


    /**
     * Sets the passengerEnName value for this PreCheckReq.
     * 
     * @param passengerEnName
     */
    public void setPassengerEnName(java.lang.String passengerEnName) {
        this.passengerEnName = passengerEnName;
    }


    /**
     * Gets the passengerType value for this PreCheckReq.
     * 
     * @return passengerType
     */
    public java.lang.Integer getPassengerType() {
        return passengerType;
    }


    /**
     * Sets the passengerType value for this PreCheckReq.
     * 
     * @param passengerType
     */
    public void setPassengerType(java.lang.Integer passengerType) {
        this.passengerType = passengerType;
    }


    /**
     * Gets the pnrRecord value for this PreCheckReq.
     * 
     * @return pnrRecord
     */
    public java.lang.String getPnrRecord() {
        return pnrRecord;
    }


    /**
     * Sets the pnrRecord value for this PreCheckReq.
     * 
     * @param pnrRecord
     */
    public void setPnrRecord(java.lang.String pnrRecord) {
        this.pnrRecord = pnrRecord;
    }


    /**
     * Gets the portNo value for this PreCheckReq.
     * 
     * @return portNo
     */
    public java.lang.Integer getPortNo() {
        return portNo;
    }


    /**
     * Sets the portNo value for this PreCheckReq.
     * 
     * @param portNo
     */
    public void setPortNo(java.lang.Integer portNo) {
        this.portNo = portNo;
    }


    /**
     * Gets the systemType value for this PreCheckReq.
     * 
     * @return systemType
     */
    public java.lang.String getSystemType() {
        return systemType;
    }


    /**
     * Sets the systemType value for this PreCheckReq.
     * 
     * @param systemType
     */
    public void setSystemType(java.lang.String systemType) {
        this.systemType = systemType;
    }


    /**
     * Gets the terminalId value for this PreCheckReq.
     * 
     * @return terminalId
     */
    public java.lang.String getTerminalId() {
        return terminalId;
    }


    /**
     * Sets the terminalId value for this PreCheckReq.
     * 
     * @param terminalId
     */
    public void setTerminalId(java.lang.String terminalId) {
        this.terminalId = terminalId;
    }


    /**
     * Gets the terminalIp value for this PreCheckReq.
     * 
     * @return terminalIp
     */
    public java.lang.String getTerminalIp() {
        return terminalIp;
    }


    /**
     * Sets the terminalIp value for this PreCheckReq.
     * 
     * @param terminalIp
     */
    public void setTerminalIp(java.lang.String terminalIp) {
        this.terminalIp = terminalIp;
    }


    /**
     * Gets the terminalTime value for this PreCheckReq.
     * 
     * @return terminalTime
     */
    public java.lang.String getTerminalTime() {
        return terminalTime;
    }


    /**
     * Sets the terminalTime value for this PreCheckReq.
     * 
     * @param terminalTime
     */
    public void setTerminalTime(java.lang.String terminalTime) {
        this.terminalTime = terminalTime;
    }


    /**
     * Gets the userId value for this PreCheckReq.
     * 
     * @return userId
     */
    public java.lang.String getUserId() {
        return userId;
    }


    /**
     * Sets the userId value for this PreCheckReq.
     * 
     * @param userId
     */
    public void setUserId(java.lang.String userId) {
        this.userId = userId;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof PreCheckReq)) return false;
        PreCheckReq other = (PreCheckReq) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.arriveAirport==null && other.getArriveAirport()==null) || 
             (this.arriveAirport!=null &&
              this.arriveAirport.equals(other.getArriveAirport()))) &&
            ((this.cruiseGroup==null && other.getCruiseGroup()==null) || 
             (this.cruiseGroup!=null &&
              this.cruiseGroup.equals(other.getCruiseGroup()))) &&
            ((this.dateOfBirth==null && other.getDateOfBirth()==null) || 
             (this.dateOfBirth!=null &&
              this.dateOfBirth.equals(other.getDateOfBirth()))) &&
            ((this.departAirport==null && other.getDepartAirport()==null) || 
             (this.departAirport!=null &&
              this.departAirport.equals(other.getDepartAirport()))) &&
            ((this.flightDate==null && other.getFlightDate()==null) || 
             (this.flightDate!=null &&
              this.flightDate.equals(other.getFlightDate()))) &&
            ((this.flightNo==null && other.getFlightNo()==null) || 
             (this.flightNo!=null &&
              this.flightNo.equals(other.getFlightNo()))) &&
            ((this.gender==null && other.getGender()==null) || 
             (this.gender!=null &&
              this.gender.equals(other.getGender()))) &&
            ((this.immigrationType==null && other.getImmigrationType()==null) || 
             (this.immigrationType!=null &&
              this.immigrationType.equals(other.getImmigrationType()))) &&
            ((this.mainDocExpiryDate==null && other.getMainDocExpiryDate()==null) || 
             (this.mainDocExpiryDate!=null &&
              this.mainDocExpiryDate.equals(other.getMainDocExpiryDate()))) &&
            ((this.mainDocNo==null && other.getMainDocNo()==null) || 
             (this.mainDocNo!=null &&
              this.mainDocNo.equals(other.getMainDocNo()))) &&
            ((this.mainDocType==null && other.getMainDocType()==null) || 
             (this.mainDocType!=null &&
              this.mainDocType.equals(other.getMainDocType()))) &&
            ((this.nationality==null && other.getNationality()==null) || 
             (this.nationality!=null &&
              this.nationality.equals(other.getNationality()))) &&
            ((this.passengerChnName==null && other.getPassengerChnName()==null) || 
             (this.passengerChnName!=null &&
              this.passengerChnName.equals(other.getPassengerChnName()))) &&
            ((this.passengerEnName==null && other.getPassengerEnName()==null) || 
             (this.passengerEnName!=null &&
              this.passengerEnName.equals(other.getPassengerEnName()))) &&
            ((this.passengerType==null && other.getPassengerType()==null) || 
             (this.passengerType!=null &&
              this.passengerType.equals(other.getPassengerType()))) &&
            ((this.pnrRecord==null && other.getPnrRecord()==null) || 
             (this.pnrRecord!=null &&
              this.pnrRecord.equals(other.getPnrRecord()))) &&
            ((this.portNo==null && other.getPortNo()==null) || 
             (this.portNo!=null &&
              this.portNo.equals(other.getPortNo()))) &&
            ((this.systemType==null && other.getSystemType()==null) || 
             (this.systemType!=null &&
              this.systemType.equals(other.getSystemType()))) &&
            ((this.terminalId==null && other.getTerminalId()==null) || 
             (this.terminalId!=null &&
              this.terminalId.equals(other.getTerminalId()))) &&
            ((this.terminalIp==null && other.getTerminalIp()==null) || 
             (this.terminalIp!=null &&
              this.terminalIp.equals(other.getTerminalIp()))) &&
            ((this.terminalTime==null && other.getTerminalTime()==null) || 
             (this.terminalTime!=null &&
              this.terminalTime.equals(other.getTerminalTime()))) &&
            ((this.userId==null && other.getUserId()==null) || 
             (this.userId!=null &&
              this.userId.equals(other.getUserId())));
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
        if (getArriveAirport() != null) {
            _hashCode += getArriveAirport().hashCode();
        }
        if (getCruiseGroup() != null) {
            _hashCode += getCruiseGroup().hashCode();
        }
        if (getDateOfBirth() != null) {
            _hashCode += getDateOfBirth().hashCode();
        }
        if (getDepartAirport() != null) {
            _hashCode += getDepartAirport().hashCode();
        }
        if (getFlightDate() != null) {
            _hashCode += getFlightDate().hashCode();
        }
        if (getFlightNo() != null) {
            _hashCode += getFlightNo().hashCode();
        }
        if (getGender() != null) {
            _hashCode += getGender().hashCode();
        }
        if (getImmigrationType() != null) {
            _hashCode += getImmigrationType().hashCode();
        }
        if (getMainDocExpiryDate() != null) {
            _hashCode += getMainDocExpiryDate().hashCode();
        }
        if (getMainDocNo() != null) {
            _hashCode += getMainDocNo().hashCode();
        }
        if (getMainDocType() != null) {
            _hashCode += getMainDocType().hashCode();
        }
        if (getNationality() != null) {
            _hashCode += getNationality().hashCode();
        }
        if (getPassengerChnName() != null) {
            _hashCode += getPassengerChnName().hashCode();
        }
        if (getPassengerEnName() != null) {
            _hashCode += getPassengerEnName().hashCode();
        }
        if (getPassengerType() != null) {
            _hashCode += getPassengerType().hashCode();
        }
        if (getPnrRecord() != null) {
            _hashCode += getPnrRecord().hashCode();
        }
        if (getPortNo() != null) {
            _hashCode += getPortNo().hashCode();
        }
        if (getSystemType() != null) {
            _hashCode += getSystemType().hashCode();
        }
        if (getTerminalId() != null) {
            _hashCode += getTerminalId().hashCode();
        }
        if (getTerminalIp() != null) {
            _hashCode += getTerminalIp().hashCode();
        }
        if (getTerminalTime() != null) {
            _hashCode += getTerminalTime().hashCode();
        }
        if (getUserId() != null) {
            _hashCode += getUserId().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(PreCheckReq.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://entryappqueryws.nia.gov.tw/webservice", "preCheckReq"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("arriveAirport");
        elemField.setXmlName(new javax.xml.namespace.QName("", "arriveAirport"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("cruiseGroup");
        elemField.setXmlName(new javax.xml.namespace.QName("", "cruiseGroup"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("dateOfBirth");
        elemField.setXmlName(new javax.xml.namespace.QName("", "dateOfBirth"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("departAirport");
        elemField.setXmlName(new javax.xml.namespace.QName("", "departAirport"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("flightDate");
        elemField.setXmlName(new javax.xml.namespace.QName("", "flightDate"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("flightNo");
        elemField.setXmlName(new javax.xml.namespace.QName("", "flightNo"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("gender");
        elemField.setXmlName(new javax.xml.namespace.QName("", "gender"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "int"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("immigrationType");
        elemField.setXmlName(new javax.xml.namespace.QName("", "immigrationType"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "int"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("mainDocExpiryDate");
        elemField.setXmlName(new javax.xml.namespace.QName("", "mainDocExpiryDate"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("mainDocNo");
        elemField.setXmlName(new javax.xml.namespace.QName("", "mainDocNo"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("mainDocType");
        elemField.setXmlName(new javax.xml.namespace.QName("", "mainDocType"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("nationality");
        elemField.setXmlName(new javax.xml.namespace.QName("", "nationality"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("passengerChnName");
        elemField.setXmlName(new javax.xml.namespace.QName("", "passengerChnName"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("passengerEnName");
        elemField.setXmlName(new javax.xml.namespace.QName("", "passengerEnName"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("passengerType");
        elemField.setXmlName(new javax.xml.namespace.QName("", "passengerType"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "int"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("pnrRecord");
        elemField.setXmlName(new javax.xml.namespace.QName("", "pnrRecord"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("portNo");
        elemField.setXmlName(new javax.xml.namespace.QName("", "portNo"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "int"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("systemType");
        elemField.setXmlName(new javax.xml.namespace.QName("", "systemType"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("terminalId");
        elemField.setXmlName(new javax.xml.namespace.QName("", "terminalId"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("terminalIp");
        elemField.setXmlName(new javax.xml.namespace.QName("", "terminalIp"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("terminalTime");
        elemField.setXmlName(new javax.xml.namespace.QName("", "terminalTime"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("userId");
        elemField.setXmlName(new javax.xml.namespace.QName("", "userId"));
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
