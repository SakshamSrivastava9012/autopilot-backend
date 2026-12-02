package com.autopilot.analyzer.runtime;

import java.util.List;
import java.util.Set;

public class AssetContract {
    private String serviceId;
    private List<String> staticDirectories;
    private List<String> publicDirectories;
    private List<String> immutableAssetPrefixes;
    private boolean requiresPrefixRewrite;

    // Kept for backward compatibility
    private Set<String> fileExtensions;
    private Set<String> requiredAssets;

    public AssetContract() {}

    public AssetContract(String serviceId, List<String> staticDirectories, List<String> publicDirectories,
                         List<String> immutableAssetPrefixes, boolean requiresPrefixRewrite,
                         Set<String> fileExtensions, Set<String> requiredAssets) {
        this.serviceId = serviceId;
        this.staticDirectories = staticDirectories;
        this.publicDirectories = publicDirectories;
        this.immutableAssetPrefixes = immutableAssetPrefixes;
        this.requiresPrefixRewrite = requiresPrefixRewrite;
        this.fileExtensions = fileExtensions;
        this.requiredAssets = requiredAssets;
    }

    public String getServiceId() { return serviceId; }
    public void setServiceId(String serviceId) { this.serviceId = serviceId; }

    public List<String> getStaticDirectories() { return staticDirectories; }
    public void setStaticDirectories(List<String> staticDirectories) { this.staticDirectories = staticDirectories; }

    public List<String> getPublicDirectories() { return publicDirectories; }
    public void setPublicDirectories(List<String> publicDirectories) { this.publicDirectories = publicDirectories; }

    public List<String> getImmutableAssetPrefixes() { return immutableAssetPrefixes; }
    public void setImmutableAssetPrefixes(List<String> immutableAssetPrefixes) { this.immutableAssetPrefixes = immutableAssetPrefixes; }

    public boolean isRequiresPrefixRewrite() { return requiresPrefixRewrite; }
    public void setRequiresPrefixRewrite(boolean requiresPrefixRewrite) { this.requiresPrefixRewrite = requiresPrefixRewrite; }

    public Set<String> getFileExtensions() { return fileExtensions; }
    public void setFileExtensions(Set<String> fileExtensions) { this.fileExtensions = fileExtensions; }

    public Set<String> getRequiredAssets() { return requiredAssets; }
    public void setRequiredAssets(Set<String> requiredAssets) { this.requiredAssets = requiredAssets; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String serviceId;
        private List<String> staticDirectories;
        private List<String> publicDirectories;
        private List<String> immutableAssetPrefixes;
        private boolean requiresPrefixRewrite;
        private Set<String> fileExtensions;
        private Set<String> requiredAssets;

        public Builder serviceId(String serviceId) { this.serviceId = serviceId; return this; }
        public Builder staticDirectories(List<String> staticDirectories) { this.staticDirectories = staticDirectories; return this; }
        public Builder publicDirectories(List<String> publicDirectories) { this.publicDirectories = publicDirectories; return this; }
        public Builder immutableAssetPrefixes(List<String> immutableAssetPrefixes) { this.immutableAssetPrefixes = immutableAssetPrefixes; return this; }
        public Builder requiresPrefixRewrite(boolean requiresPrefixRewrite) { this.requiresPrefixRewrite = requiresPrefixRewrite; return this; }
        public Builder fileExtensions(Set<String> fileExtensions) { this.fileExtensions = fileExtensions; return this; }
        public Builder requiredAssets(Set<String> requiredAssets) { this.requiredAssets = requiredAssets; return this; }

        public AssetContract build() {
            return new AssetContract(serviceId, staticDirectories, publicDirectories, immutableAssetPrefixes, requiresPrefixRewrite, fileExtensions, requiredAssets);
        }
    }
}
