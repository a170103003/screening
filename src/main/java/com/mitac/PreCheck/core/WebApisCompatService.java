package com.mitac.PreCheck.core;

import java.rmi.Remote;

import org.apache.axis.client.Stub;
import org.springframework.stereotype.Service;

import com.mitac.PreCheck.config.BaseUrlContextHolder;
import com.mitac.PreCheck.config.LegacyWsProperties;

import tw.gov.nia.entryappqueryws.webservice.FuzzyMatchReq;
import tw.gov.nia.entryappqueryws.webservice.FuzzyMatchResp;
import tw.gov.nia.entryappqueryws.webservice.PreCheckReq;
import tw.gov.nia.entryappqueryws.webservice.PreCheckResp;
import tw.gov.nia.entryappqueryws.webservice.PreCheckWebService_PortType;
import tw.gov.nia.entryappqueryws.webservice.PreCheckWebService_ServiceLocator;
import tw.gov.nia.entryappqueryws.webservice.PreFuzzyMatchWebService_PortType;
import tw.gov.nia.entryappqueryws.webservice.PreFuzzyMatchWebService_ServiceLocator;

@Service
public class WebApisCompatService {

    private final LegacyWsProperties properties;

    public WebApisCompatService(LegacyWsProperties properties) {
        this.properties = properties;
    }

    public PreCheckResp evaluatePreCheck(PreCheckReq request) throws Exception {
        PreCheckWebService_ServiceLocator locator = new PreCheckWebService_ServiceLocator();
        locator.setPreCheckWebServicePortEndpointAddress(resolveUrl(properties.getPreCheckPath()));
        PreCheckWebService_PortType port = locator.getPreCheckWebServicePort();
        configureTimeout(port, properties.getWebApisTimeoutMs());
        return port.preCheckPerson(request);
    }

    public FuzzyMatchResp evaluatePreFuzzyMatch(FuzzyMatchReq request) throws Exception {
        PreFuzzyMatchWebService_ServiceLocator locator = new PreFuzzyMatchWebService_ServiceLocator();
        locator.setPreFuzzyMatchWebServicePortEndpointAddress(resolveUrl(properties.getPreFuzzyMatchPath()));
        PreFuzzyMatchWebService_PortType port = locator.getPreFuzzyMatchWebServicePort();
        configureTimeout(port, properties.getWebApisTimeoutMs());
        return port.prefuzzyMatch(request);
    }

    private String resolveUrl(String path) {
        // BaseUrlContextHolder is set by BaseUrlOverrideFilter when X-Base-Url-Key=2 header is present.
        String baseUrl = BaseUrlContextHolder.get();
        if (baseUrl == null || baseUrl.isBlank()) {
            baseUrl = properties.getBaseUrl();
        }
        if (baseUrl == null) baseUrl = "";
        if (path == null) path = "";
        return baseUrl + path;
    }

    private static void configureTimeout(Remote port, int timeoutMs) {
        if (port instanceof Stub stub && timeoutMs > 0) {
            stub.setTimeout(timeoutMs);
        }
    }
}
