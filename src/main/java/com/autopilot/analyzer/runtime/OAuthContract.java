package com.autopilot.analyzer.runtime;

import java.util.List;

public class OAuthContract {
    private String serviceId;
    private boolean supportsOAuth;
    private String callbackUrlPath;
    private List<String> oauthPrefixes;
    private String loginUrl;
    private String provider;

    public OAuthContract() {}

    public OAuthContract(String serviceId, boolean supportsOAuth, String callbackUrlPath, List<String> oauthPrefixes, String loginUrl, String provider) {
        this.serviceId = serviceId;
        this.supportsOAuth = supportsOAuth;
        this.callbackUrlPath = callbackUrlPath;
        this.oauthPrefixes = oauthPrefixes;
        this.loginUrl = loginUrl;
        this.provider = provider;
    }

    public String getServiceId() { return serviceId; }
    public void setServiceId(String serviceId) { this.serviceId = serviceId; }

    public boolean isSupportsOAuth() { return supportsOAuth; }
    public void setSupportsOAuth(boolean supportsOAuth) { this.supportsOAuth = supportsOAuth; }

    public String getCallbackUrlPath() { return callbackUrlPath; }
    public void setCallbackUrlPath(String callbackUrlPath) { this.callbackUrlPath = callbackUrlPath; }

    public List<String> getOauthPrefixes() { return oauthPrefixes; }
    public void setOauthPrefixes(List<String> oauthPrefixes) { this.oauthPrefixes = oauthPrefixes; }

    public String getLoginUrl() { return loginUrl; }
    public void setLoginUrl(String loginUrl) { this.loginUrl = loginUrl; }

    public String getProvider() { return provider; }
    public void setProvider(String provider) { this.provider = provider; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String serviceId;
        private boolean supportsOAuth;
        private String callbackUrlPath;
        private List<String> oauthPrefixes;
        private String loginUrl;
        private String provider;

        public Builder serviceId(String serviceId) { this.serviceId = serviceId; return this; }
        public Builder supportsOAuth(boolean supportsOAuth) { this.supportsOAuth = supportsOAuth; return this; }
        public Builder callbackUrlPath(String callbackUrlPath) { this.callbackUrlPath = callbackUrlPath; return this; }
        public Builder oauthPrefixes(List<String> oauthPrefixes) { this.oauthPrefixes = oauthPrefixes; return this; }
        public Builder loginUrl(String loginUrl) { this.loginUrl = loginUrl; return this; }
        public Builder provider(String provider) { this.provider = provider; return this; }

        public OAuthContract build() {
            return new OAuthContract(serviceId, supportsOAuth, callbackUrlPath, oauthPrefixes, loginUrl, provider);
        }
    }
}
