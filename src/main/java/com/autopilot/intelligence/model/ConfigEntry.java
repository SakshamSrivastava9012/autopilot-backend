package com.autopilot.intelligence.model;

/**
 * A detected configuration entry — key/value pair with source file metadata.
 */
public class ConfigEntry {
    private String key;
    private String value;
    private String sourceFile;
    private boolean secret;
    private String normalizedKey; // e.g. DB_PASSWORD

    public ConfigEntry() {}

    public ConfigEntry(String key, String value, String sourceFile, boolean secret, String normalizedKey) {
        this.key = key;
        this.value = value;
        this.sourceFile = sourceFile;
        this.secret = secret;
        this.normalizedKey = normalizedKey;
    }

    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }

    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }

    public String getSourceFile() { return sourceFile; }
    public void setSourceFile(String sourceFile) { this.sourceFile = sourceFile; }

    public boolean isSecret() { return secret; }
    public void setSecret(boolean secret) { this.secret = secret; }

    public String getNormalizedKey() { return normalizedKey; }
    public void setNormalizedKey(String normalizedKey) { this.normalizedKey = normalizedKey; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String key;
        private String value;
        private String sourceFile;
        private boolean secret;
        private String normalizedKey;

        public Builder key(String key) { this.key = key; return this; }
        public Builder value(String value) { this.value = value; return this; }
        public Builder sourceFile(String sourceFile) { this.sourceFile = sourceFile; return this; }
        public Builder secret(boolean secret) { this.secret = secret; return this; }
        public Builder normalizedKey(String normalizedKey) { this.normalizedKey = normalizedKey; return this; }

        public ConfigEntry build() {
            return new ConfigEntry(key, value, sourceFile, secret, normalizedKey);
        }
    }
}
