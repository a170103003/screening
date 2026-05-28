package com.mitac.PreCheck.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "legacy.ws")
public class LegacyWsProperties {
    private String baseUrl;
    private String baseUrl2;
    private String entryCheckPath;
    private String exitCheckPath;
    private String preCheckPath;
    private String preFuzzyMatchPath;
    private String accurateMatchPath;
    private String accMatchOutPath;
    private String fzMatchOutPath;
    private String fuzzyMatchPath;
    private String txnNiaCheckPath;
    private int timeoutMs = 2600;
    private int webApisTimeoutMs = 30000;

    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }

    public String getBaseUrl2() { return baseUrl2; }
    public void setBaseUrl2(String baseUrl2) { this.baseUrl2 = baseUrl2; }

    public String getEntryCheckPath() { return entryCheckPath; }
    public void setEntryCheckPath(String entryCheckPath) { this.entryCheckPath = entryCheckPath; }

    public String getExitCheckPath() { return exitCheckPath; }
    public void setExitCheckPath(String exitCheckPath) { this.exitCheckPath = exitCheckPath; }

    public String getPreCheckPath() { return preCheckPath; }
    public void setPreCheckPath(String preCheckPath) { this.preCheckPath = preCheckPath; }

    public String getPreFuzzyMatchPath() { return preFuzzyMatchPath; }
    public void setPreFuzzyMatchPath(String preFuzzyMatchPath) { this.preFuzzyMatchPath = preFuzzyMatchPath; }

    public String getAccurateMatchPath() { return accurateMatchPath; }
    public void setAccurateMatchPath(String accurateMatchPath) { this.accurateMatchPath = accurateMatchPath; }

    public String getAccMatchOutPath() { return accMatchOutPath; }
    public void setAccMatchOutPath(String accMatchOutPath) { this.accMatchOutPath = accMatchOutPath; }

    public String getFzMatchOutPath() { return fzMatchOutPath; }
    public void setFzMatchOutPath(String fzMatchOutPath) { this.fzMatchOutPath = fzMatchOutPath; }

    public String getFuzzyMatchPath() { return fuzzyMatchPath; }
    public void setFuzzyMatchPath(String fuzzyMatchPath) { this.fuzzyMatchPath = fuzzyMatchPath; }

    public String getTxnNiaCheckPath() { return txnNiaCheckPath; }
    public void setTxnNiaCheckPath(String txnNiaCheckPath) { this.txnNiaCheckPath = txnNiaCheckPath; }

    public int getTimeoutMs() { return timeoutMs; }
    public void setTimeoutMs(int timeoutMs) { this.timeoutMs = timeoutMs; }

    public int getWebApisTimeoutMs() { return webApisTimeoutMs; }
    public void setWebApisTimeoutMs(int webApisTimeoutMs) { this.webApisTimeoutMs = webApisTimeoutMs; }
}
