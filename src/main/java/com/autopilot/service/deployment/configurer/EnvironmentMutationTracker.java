package com.autopilot.service.deployment.configurer;

import java.util.*;

/**
 * A Map wrapper that delegates reads to a backing map but intercepts
 * and tracks any attempted mutation. When mutation is detected, it logs
 * the details (timestamp, class, method, old/new value, and stack trace)
 * and throws {@link EnvironmentMutationException}.
 *
 * @since V8.2 — Environment Pipeline Ownership Fix
 */
public final class EnvironmentMutationTracker implements Map<String, String> {

    private final Map<String, String> delegate;

    public EnvironmentMutationTracker(Map<String, String> delegate) {
        this.delegate = Objects.requireNonNull(delegate);
    }

    private void handleMutation(String key, String oldValue, String newValue, String method) {
        String timestamp = java.time.Instant.now().toString();

        // Find calling class/method from stack trace
        StackTraceElement[] stack = Thread.currentThread().getStackTrace();
        String callerClass = "Unknown";
        String callerMethod = "Unknown";
        if (stack.length > 3) {
            // Find first element outside this tracker
            for (int i = 2; i < stack.length; i++) {
                String className = stack[i].getClassName();
                if (!className.equals(EnvironmentMutationTracker.class.getName()) &&
                    !className.equals(Thread.class.getName())) {
                    callerClass = className;
                    callerMethod = stack[i].getMethodName();
                    break;
                }
            }
        }

        System.err.println("❌ ILLEGAL ENVIRONMENT MUTATION DETECTED!");
        System.err.println("Timestamp: " + timestamp);
        System.err.println("Mutated Key: " + key);
        System.err.println("OLD: " + (oldValue == null ? "<missing>" : oldValue));
        System.err.println("NEW: " + (newValue == null ? "<missing>" : newValue));
        System.err.println("Mutated by: " + callerClass + "." + callerMethod + "() via " + method);
        System.err.println("Stack trace:");
        for (StackTraceElement ste : stack) {
            System.err.println("  at " + ste);
        }

        throw new EnvironmentMutationException(
                "Environment mutation is forbidden after FrameworkConfigurer stage! Key: " + key +
                ", OLD: " + oldValue + ", NEW: " + newValue + ", Mutated by: " + callerClass + "." + callerMethod
        );
    }

    @Override
    public int size() {
        return delegate.size();
    }

    @Override
    public boolean isEmpty() {
        return delegate.isEmpty();
    }

    @Override
    public boolean containsKey(Object key) {
        return delegate.containsKey(key);
    }

    @Override
    public boolean containsValue(Object value) {
        return delegate.containsValue(value);
    }

    @Override
    public String get(Object key) {
        return delegate.get(key);
    }

    @Override
    public String put(String key, String value) {
        String old = delegate.get(key);
        handleMutation(key, old, value, "put");
        return old;
    }

    @Override
    public String remove(Object key) {
        String old = delegate.get(key);
        handleMutation(String.valueOf(key), old, null, "remove");
        return old;
    }

    @Override
    public void putAll(Map<? extends String, ? extends String> m) {
        for (var entry : m.entrySet()) {
            String old = delegate.get(entry.getKey());
            handleMutation(entry.getKey(), old, entry.getValue(), "putAll");
        }
    }

    @Override
    public void clear() {
        handleMutation("<all>", "keys present", "<empty>", "clear");
    }

    @Override
    public Set<String> keySet() {
        // Return unmodifiable set to prevent mutations via keySet iterator/remove
        return Collections.unmodifiableSet(delegate.keySet());
    }

    @Override
    public Collection<String> values() {
        return Collections.unmodifiableCollection(delegate.values());
    }

    @Override
    public Set<Entry<String, String>> entrySet() {
        // Wrap entries so they can't be mutated via setValue()
        Set<Entry<String, String>> rawEntries = delegate.entrySet();
        Set<Entry<String, String>> wrapped = new LinkedHashSet<>();
        for (var entry : rawEntries) {
            wrapped.add(new Entry<String, String>() {
                @Override
                public String getKey() {
                    return entry.getKey();
                }

                @Override
                public String getValue() {
                    return entry.getValue();
                }

                @Override
                public String setValue(String value) {
                    String old = entry.getValue();
                    handleMutation(entry.getKey(), old, value, "Entry.setValue");
                    return old;
                }
            });
        }
        return Collections.unmodifiableSet(wrapped);
    }
}
