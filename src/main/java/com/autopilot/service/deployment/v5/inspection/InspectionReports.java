package com.autopilot.service.deployment.v5.inspection;

import java.util.List;

/**
 * Reports produced by the inspection pipeline.
 *
 * @since V5.3
 */
public class InspectionReports {

    public static class RuntimeInspectionReport {
        private String imageId;
        private String runtimeType;
        private int portsDiscovered;
        private String healthStrategy;
        private boolean hasDockerHealthcheck;
        private long inspectionDurationMs;
        private List<String> warnings;

        public RuntimeInspectionReport() {}
        public RuntimeInspectionReport(String imageId, String runtimeType, int portsDiscovered, String healthStrategy,
                                       boolean hasDockerHealthcheck, long inspectionDurationMs, List<String> warnings) {
            this.imageId = imageId;
            this.runtimeType = runtimeType;
            this.portsDiscovered = portsDiscovered;
            this.healthStrategy = healthStrategy;
            this.hasDockerHealthcheck = hasDockerHealthcheck;
            this.inspectionDurationMs = inspectionDurationMs;
            this.warnings = warnings;
        }

        public String getImageId() { return imageId; }
        public void setImageId(String imageId) { this.imageId = imageId; }
        public String getRuntimeType() { return runtimeType; }
        public void setRuntimeType(String runtimeType) { this.runtimeType = runtimeType; }
        public int getPortsDiscovered() { return portsDiscovered; }
        public void setPortsDiscovered(int portsDiscovered) { this.portsDiscovered = portsDiscovered; }
        public String getHealthStrategy() { return healthStrategy; }
        public void setHealthStrategy(String healthStrategy) { this.healthStrategy = healthStrategy; }
        public boolean isHasDockerHealthcheck() { return hasDockerHealthcheck; }
        public void setHasDockerHealthcheck(boolean hasDockerHealthcheck) { this.hasDockerHealthcheck = hasDockerHealthcheck; }
        public long getInspectionDurationMs() { return inspectionDurationMs; }
        public void setInspectionDurationMs(long inspectionDurationMs) { this.inspectionDurationMs = inspectionDurationMs; }
        public List<String> getWarnings() { return warnings; }
        public void setWarnings(List<String> warnings) { this.warnings = warnings; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private String imageId;
            private String runtimeType;
            private int portsDiscovered;
            private String healthStrategy;
            private boolean hasDockerHealthcheck;
            private long inspectionDurationMs;
            private List<String> warnings;
            public Builder imageId(String imageId) { this.imageId = imageId; return this; }
            public Builder runtimeType(String runtimeType) { this.runtimeType = runtimeType; return this; }
            public Builder portsDiscovered(int portsDiscovered) { this.portsDiscovered = portsDiscovered; return this; }
            public Builder healthStrategy(String healthStrategy) { this.healthStrategy = healthStrategy; return this; }
            public Builder hasDockerHealthcheck(boolean hasDockerHealthcheck) { this.hasDockerHealthcheck = hasDockerHealthcheck; return this; }
            public Builder inspectionDurationMs(long inspectionDurationMs) { this.inspectionDurationMs = inspectionDurationMs; return this; }
            public Builder warnings(List<String> warnings) { this.warnings = warnings; return this; }
            public RuntimeInspectionReport build() { return new RuntimeInspectionReport(imageId, runtimeType, portsDiscovered, healthStrategy, hasDockerHealthcheck, inspectionDurationMs, warnings); }
        }
    }

    public static class AssetDiscoveryReport {
        private int totalAssets;
        private int cacheableAssets;
        private int basePathSensitiveAssets;
        private List<String> staticRoots;
        private List<String> warnings;

        public AssetDiscoveryReport() {}
        public AssetDiscoveryReport(int totalAssets, int cacheableAssets, int basePathSensitiveAssets, List<String> staticRoots, List<String> warnings) {
            this.totalAssets = totalAssets;
            this.cacheableAssets = cacheableAssets;
            this.basePathSensitiveAssets = basePathSensitiveAssets;
            this.staticRoots = staticRoots;
            this.warnings = warnings;
        }

        public int getTotalAssets() { return totalAssets; }
        public void setTotalAssets(int totalAssets) { this.totalAssets = totalAssets; }
        public int getCacheableAssets() { return cacheableAssets; }
        public void setCacheableAssets(int cacheableAssets) { this.cacheableAssets = cacheableAssets; }
        public int getBasePathSensitiveAssets() { return basePathSensitiveAssets; }
        public void setBasePathSensitiveAssets(int basePathSensitiveAssets) { this.basePathSensitiveAssets = basePathSensitiveAssets; }
        public List<String> getStaticRoots() { return staticRoots; }
        public void setStaticRoots(List<String> staticRoots) { this.staticRoots = staticRoots; }
        public List<String> getWarnings() { return warnings; }
        public void setWarnings(List<String> warnings) { this.warnings = warnings; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private int totalAssets;
            private int cacheableAssets;
            private int basePathSensitiveAssets;
            private List<String> staticRoots;
            private List<String> warnings;
            public Builder totalAssets(int totalAssets) { this.totalAssets = totalAssets; return this; }
            public Builder cacheableAssets(int cacheableAssets) { this.cacheableAssets = cacheableAssets; return this; }
            public Builder basePathSensitiveAssets(int basePathSensitiveAssets) { this.basePathSensitiveAssets = basePathSensitiveAssets; return this; }
            public Builder staticRoots(List<String> staticRoots) { this.staticRoots = staticRoots; return this; }
            public Builder warnings(List<String> warnings) { this.warnings = warnings; return this; }
            public AssetDiscoveryReport build() { return new AssetDiscoveryReport(totalAssets, cacheableAssets, basePathSensitiveAssets, staticRoots, warnings); }
        }
    }

    public static class CompatibilityReport {
        private boolean spaDetected;
        private boolean ssrDetected;
        private boolean websocketDetected;
        private boolean oauthDetected;
        private int capabilitiesDetected;
        private List<String> warnings;

        public CompatibilityReport() {}
        public CompatibilityReport(boolean spaDetected, boolean ssrDetected, boolean websocketDetected, boolean oauthDetected, int capabilitiesDetected, List<String> warnings) {
            this.spaDetected = spaDetected;
            this.ssrDetected = ssrDetected;
            this.websocketDetected = websocketDetected;
            this.oauthDetected = oauthDetected;
            this.capabilitiesDetected = capabilitiesDetected;
            this.warnings = warnings;
        }

        public boolean isSpaDetected() { return spaDetected; }
        public void setSpaDetected(boolean spaDetected) { this.spaDetected = spaDetected; }
        public boolean isSsrDetected() { return ssrDetected; }
        public void setSsrDetected(boolean ssrDetected) { this.ssrDetected = ssrDetected; }
        public boolean isWebsocketDetected() { return websocketDetected; }
        public void setWebsocketDetected(boolean websocketDetected) { this.websocketDetected = websocketDetected; }
        public boolean isOauthDetected() { return oauthDetected; }
        public void setOauthDetected(boolean oauthDetected) { this.oauthDetected = oauthDetected; }
        public int getCapabilitiesDetected() { return capabilitiesDetected; }
        public void setCapabilitiesDetected(int capabilitiesDetected) { this.capabilitiesDetected = capabilitiesDetected; }
        public List<String> getWarnings() { return warnings; }
        public void setWarnings(List<String> warnings) { this.warnings = warnings; }

        public static Builder builder() { return new Builder(); }

        public static class Builder {
            private boolean spaDetected;
            private boolean ssrDetected;
            private boolean websocketDetected;
            private boolean oauthDetected;
            private int capabilitiesDetected;
            private List<String> warnings;
            public Builder spaDetected(boolean spaDetected) { this.spaDetected = spaDetected; return this; }
            public Builder ssrDetected(boolean ssrDetected) { this.ssrDetected = ssrDetected; return this; }
            public Builder websocketDetected(boolean websocketDetected) { this.websocketDetected = websocketDetected; return this; }
            public Builder oauthDetected(boolean oauthDetected) { this.oauthDetected = oauthDetected; return this; }
            public Builder capabilitiesDetected(int capabilitiesDetected) { this.capabilitiesDetected = capabilitiesDetected; return this; }
            public Builder warnings(List<String> warnings) { this.warnings = warnings; return this; }
            public CompatibilityReport build() { return new CompatibilityReport(spaDetected, ssrDetected, websocketDetected, oauthDetected, capabilitiesDetected, warnings); }
        }
    }
}
