package com.mitac.PreCheck.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import jakarta.annotation.PostConstruct;
import java.security.cert.X509Certificate;

/**
 * 信任所有 SSL 憑證（適用於內部自簽憑證環境）。
 * 啟用條件：legacy.ws.trust-all-ssl=true
 *
 * 警告：此設定僅適合在受控的內網環境使用，不應在公開網路上使用。
 */
@Configuration
@ConditionalOnProperty(name = "legacy.ws.trust-all-ssl", havingValue = "true")
public class TrustAllSslConfig {

    private static final Logger log = LoggerFactory.getLogger(TrustAllSslConfig.class);

    @PostConstruct
    public void disableSslVerification() {
        try {
            // 建立信任所有憑證的 TrustManager
            TrustManager[] trustAllCerts = new TrustManager[]{
                new X509TrustManager() {
                    public X509Certificate[] getAcceptedIssuers() { return new X509Certificate[0]; }
                    public void checkClientTrusted(X509Certificate[] certs, String authType) { }
                    public void checkServerTrusted(X509Certificate[] certs, String authType) { }
                }
            };

            // 安裝信任所有的 SSLContext
            SSLContext sc = SSLContext.getInstance("TLS");
            sc.init(null, trustAllCerts, new java.security.SecureRandom());

            // SSLContext.setDefault() 影響 SSLSocketFactory.getDefault()，
            // Axis 1.4 走這條路，必須設定這個才有效
            SSLContext.setDefault(sc);

            // 同時更新 HttpsURLConnection（以防其他元件走這條路）
            HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());

            // 停用 Hostname 檢查
            HostnameVerifier allHostsValid = (hostname, session) -> true;
            HttpsURLConnection.setDefaultHostnameVerifier(allHostsValid);

            log.warn("[TrustAllSslConfig] SSL certificate verification DISABLED. " +
                     "Use only in a controlled internal network environment.");
        } catch (Exception e) {
            log.error("[TrustAllSslConfig] Failed to disable SSL verification", e);
        }
    }
}
