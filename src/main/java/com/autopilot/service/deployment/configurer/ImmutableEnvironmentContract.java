package com.autopilot.service.deployment.configurer;

import java.util.*;
import java.util.function.BiConsumer;

/**
 * Immutable environment contract that is the single source of truth
 * for all environment variables from the point where
 * {@link FrameworkDeploymentConfigurer} completes until docker run.
 *
 * <p>Once created, any attempt to mutate the backing map throws
 * {@link EnvironmentMutationException}. Downstream stages must read
 * from this contract and may NOT rebuild, copy, or replace the map.
 *
 * @since V8.2 — Environment Pipeline Ownership Fix
 */
public final class ImmutableEnvironmentContract {

    private final Map<String, String> environment;
    private final String frameworkName;
    private final int identityHash;

    private ImmutableEnvironmentContract(Map<String, String> environment, String frameworkName) {
        this.environment = new EnvironmentMutationTracker(new LinkedHashMap<>(environment));
        this.frameworkName = frameworkName;
        this.identityHash = System.identityHashCode(this.environment);
    }

    /**
     * Creates the contract from the output of {@link FrameworkDeploymentConfigurer#buildEnvironment}.
     * The map is frozen at this point.
     */
    public static ImmutableEnvironmentContract freeze(Map<String, String> env, String frameworkName) {
        ImmutableEnvironmentContract contract = new ImmutableEnvironmentContract(env, frameworkName);
        contract.auditStage("FrameworkConfigurer");
        return contract;
    }

    /**
     * Returns the immutable environment map. Any mutation attempt on the
     * returned map will throw {@link UnsupportedOperationException}.
     */
    public Map<String, String> getEnvironment() {
        return environment;
    }

    /**
     * Merges this contract's environment into a target map using putIfAbsent
     * semantics — the contract's values only fill in keys that are missing.
     * This is the ONLY sanctioned way to combine this contract with other
     * environment sources.
     */
    public void mergeInto(Map<String, String> target) {
        for (Map.Entry<String, String> entry : environment.entrySet()) {
            target.putIfAbsent(entry.getKey(), entry.getValue());
        }
    }

    /**
     * Merges this contract's environment into a target map with override
     * semantics — the contract's values always win.
     */
    public void overrideInto(Map<String, String> target) {
        target.putAll(environment);
    }

    /**
     * Prints structured audit diagnostics for this stage.
     */
    public void auditStage(String stageName) {
        System.out.println("────────────────────────────────────");
        System.out.println("Stage: " + stageName);
        System.out.println("Environment Identity: " + identityHash);
        System.out.println("Framework: " + frameworkName);
        System.out.println("Size: " + environment.size());
        String allowedHosts = environment.get("ALLOWED_HOSTS");
        if (allowedHosts != null) {
            System.out.println("ALLOWED_HOSTS= " + allowedHosts);
        }
        System.out.println("────────────────────────────────────");
    }

    /**
     * Verifies that the given resolved flags still contain ALLOWED_HOSTS
     * with the expected value.
     */
    public void verifyInFlags(List<String> flags, String stageName) {
        String expected = environment.get("ALLOWED_HOSTS");
        if (expected == null) return; // no ALLOWED_HOSTS to verify

        boolean found = false;
        for (String flag : flags) {
            if (flag.contains("ALLOWED_HOSTS=")) {
                found = true;
                if (!flag.contains(expected)) {
                    throw new EnvironmentMutationException(
                            "ALLOWED_HOSTS was mutated at stage [" + stageName + "]. " +
                            "Expected to contain [" + expected + "] but flag is [" + flag + "]");
                }
                break;
            }
        }

        if (!found) {
            throw new EnvironmentMutationException(
                    "ALLOWED_HOSTS was dropped at stage [" + stageName + "]. " +
                    "Expected [" + expected + "] but no ALLOWED_HOSTS flag found in " + flags.size() + " flags.");
        }
    }

    public int getIdentityHash() {
        return identityHash;
    }
}
