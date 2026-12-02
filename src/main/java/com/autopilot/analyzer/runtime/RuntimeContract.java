package com.autopilot.analyzer.runtime;

public class RuntimeContract {
    private String serviceId;
    private RoutingContract routing;
    private AssetContract assets;
    private HealthContract health;
    private OAuthContract oauth;
    private RuntimeCapabilities capabilities;
    private String externalBrowserUrl;

    public RuntimeContract() {}

    public RuntimeContract(String serviceId, RoutingContract routing, AssetContract assets,
                           HealthContract health, OAuthContract oauth, RuntimeCapabilities capabilities,
                           String externalBrowserUrl) {
        this.serviceId = serviceId;
        this.routing = routing;
        this.assets = assets;
        this.health = health;
        this.oauth = oauth;
        this.capabilities = capabilities;
        this.externalBrowserUrl = externalBrowserUrl;
    }

    public String getServiceId() { return serviceId; }
    public void setServiceId(String serviceId) { this.serviceId = serviceId; }

    public RoutingContract getRouting() { return routing; }
    public void setRouting(RoutingContract routing) { this.routing = routing; }

    public AssetContract getAssets() { return assets; }
    public void setAssets(AssetContract assets) { this.assets = assets; }

    public HealthContract getHealth() { return health; }
    public void setHealth(HealthContract health) { this.health = health; }

    public OAuthContract getOauth() { return oauth; }
    public void setOauth(OAuthContract oauth) { this.oauth = oauth; }

    public RuntimeCapabilities getCapabilities() { return capabilities; }
    public void setCapabilities(RuntimeCapabilities capabilities) { this.capabilities = capabilities; }

    public String getExternalBrowserUrl() { return externalBrowserUrl; }
    public void setExternalBrowserUrl(String externalBrowserUrl) { this.externalBrowserUrl = externalBrowserUrl; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String serviceId;
        private RoutingContract routing;
        private AssetContract assets;
        private HealthContract health;
        private OAuthContract oauth;
        private RuntimeCapabilities capabilities;
        private String externalBrowserUrl;

        public Builder serviceId(String serviceId) { this.serviceId = serviceId; return this; }
        public Builder routing(RoutingContract routing) { this.routing = routing; return this; }
        public Builder assets(AssetContract assets) { this.assets = assets; return this; }
        public Builder health(HealthContract health) { this.health = health; return this; }
        public Builder oauth(OAuthContract oauth) { this.oauth = oauth; return this; }
        public Builder capabilities(RuntimeCapabilities capabilities) { this.capabilities = capabilities; return this; }
        public Builder externalBrowserUrl(String externalBrowserUrl) { this.externalBrowserUrl = externalBrowserUrl; return this; }

        public RuntimeContract build() {
            return new RuntimeContract(serviceId, routing, assets, health, oauth, capabilities, externalBrowserUrl);
        }
    }
}
