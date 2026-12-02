package com.autopilot.service.deployment.v5.runtime.startup;

public enum MigrationStrategy {
    DJANGO_MIGRATE, SPRING_MIGRATE, FLYWAY, LIQUIBASE, DOCKER_ENTRYPOINT, NONE, GENERIC
}
