package com.autopilot.service.deployment.v5.negotiation;

/**
 * Immutable contract describing detected migration tooling.
 * Detection only — never executes migrations.
 *
 * @since V5.2
 */
public class MigrationContract {
    private String tool;            // FLYWAY, LIQUIBASE, PRISMA, ALEMBIC, RAILS, LARAVEL, DJANGO, HIBERNATE_AUTO, NONE
    private String detectedVersion;
    private String migrationsPath;  // e.g. "db/migration", "prisma/migrations"
    private String source;          // Where this was detected
    private boolean autoMigrate;    // Does the app auto-migrate on startup?

    public MigrationContract() {}

    public MigrationContract(String tool, String detectedVersion, String migrationsPath, String source, boolean autoMigrate) {
        this.tool = tool;
        this.detectedVersion = detectedVersion;
        this.migrationsPath = migrationsPath;
        this.source = source;
        this.autoMigrate = autoMigrate;
    }

    public String getTool() { return tool; }
    public void setTool(String tool) { this.tool = tool; }

    public String getDetectedVersion() { return detectedVersion; }
    public void setDetectedVersion(String detectedVersion) { this.detectedVersion = detectedVersion; }

    public String getMigrationsPath() { return migrationsPath; }
    public void setMigrationsPath(String migrationsPath) { this.migrationsPath = migrationsPath; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public boolean isAutoMigrate() { return autoMigrate; }
    public void setAutoMigrate(boolean autoMigrate) { this.autoMigrate = autoMigrate; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String tool;
        private String detectedVersion;
        private String migrationsPath;
        private String source;
        private boolean autoMigrate;

        public Builder tool(String tool) { this.tool = tool; return this; }
        public Builder detectedVersion(String detectedVersion) { this.detectedVersion = detectedVersion; return this; }
        public Builder migrationsPath(String migrationsPath) { this.migrationsPath = migrationsPath; return this; }
        public Builder source(String source) { this.source = source; return this; }
        public Builder autoMigrate(boolean autoMigrate) { this.autoMigrate = autoMigrate; return this; }

        public MigrationContract build() {
            return new MigrationContract(tool, detectedVersion, migrationsPath, source, autoMigrate);
        }
    }
}
