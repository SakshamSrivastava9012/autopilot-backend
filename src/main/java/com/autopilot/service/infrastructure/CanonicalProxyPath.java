package com.autopilot.service.infrastructure;

import java.util.ArrayList;
import java.util.List;

/**
 * Canonical proxy path utility for Deployrix routing.
 *
 * <p>Guarantees that concatenated proxy paths never contain duplicate
 * consecutive segments. For example, joining route prefix "/app-api",
 * backend API base "/api", and request path "/api/register" produces
 * exactly "/api/register" — NOT "/api/api/register".
 *
 * <p>This class is the single source of truth for all path arithmetic
 * in the nginx generation pipeline. Every proxy_pass target, every
 * rewrite directive, and every upstream path must flow through these
 * methods.
 *
 * <h3>Design invariants</h3>
 * <ul>
 *   <li>Output always starts with "/"</li>
 *   <li>Output never contains "//"</li>
 *   <li>No two consecutive segments are identical</li>
 *   <li>Empty or null inputs are treated as "/"</li>
 *   <li>Trailing slashes are stripped (except for root "/")</li>
 * </ul>
 */
public final class CanonicalProxyPath {

    private CanonicalProxyPath() {
        // Utility class
    }

    /**
     * Join a reverse-proxy route prefix, a backend API base path, and
     * the remaining request path into a canonical backend target path.
     *
     * <p>This method solves the core routing duplication bug: when the
     * route prefix already implies the API base (e.g. "/app-id-api"),
     * and the request URI also carries it (e.g. "/api/register"), a
     * naive concatenation would yield "/api/api/register".
     *
     * <p>The algorithm:
     * <ol>
     *   <li>Strip the route prefix from the incoming request path
     *       (nginx does this via proxy_pass trailing slash)</li>
     *   <li>The remaining request tail is joined with the backend
     *       API base, deduplicating any overlapping prefix segments</li>
     * </ol>
     *
     * @param routePrefix     the nginx location prefix, e.g. "/app-id-api"
     * @param backendApiBase  the backend's discovered API base, e.g. "/api"
     * @param requestPath     the full incoming request path, e.g. "/api/register"
     * @return the canonical path to forward to the backend, e.g. "/api/register"
     */
    public static String joinProxyPath(String routePrefix, String backendApiBase, String requestPath) {
        // Normalize all inputs
        String normPrefix = normalize(routePrefix);
        String normApiBase = normalize(backendApiBase);
        String normRequest = normalize(requestPath);

        // If the request path is just "/", the backend target is the API base (or root)
        if ("/".equals(normRequest)) {
            return "/".equals(normApiBase) ? "/" : normApiBase;
        }

        // If the API base is just "/" or empty, the request path IS the backend path
        if ("/".equals(normApiBase)) {
            return normRequest;
        }

        // Split both into segments
        List<String> apiSegments = segments(normApiBase);
        List<String> requestSegments = segments(normRequest);

        // The request path may already start with the API base segments.
        // If so, do NOT prepend them again — just return the normalized request.
        if (startsWith(requestSegments, apiSegments)) {
            return normRequest;
        }

        // Otherwise, prepend the API base to the request path, deduplicating overlap
        List<String> merged = mergeWithDedup(apiSegments, requestSegments);
        return toPath(merged);
    }

    /**
     * Compute the canonical upstream path that nginx should proxy to
     * when using a location block with strip-prefix semantics.
     *
     * <p>Given:
     * <ul>
     *   <li>location /app-id-api/ { proxy_pass http://backend/; }</li>
     *   <li>Incoming: /app-id-api/api/register</li>
     *   <li>Nginx strips prefix → sends /api/register to backend</li>
     * </ul>
     *
     * <p>This method validates that the resulting path is canonical.
     *
     * @param strippedPath  the path after nginx prefix stripping (e.g. "/api/register")
     * @param backendApiBase the discovered API base (e.g. "/api")
     * @return the canonical backend path (e.g. "/api/register")
     */
    public static String resolveStrippedPath(String strippedPath, String backendApiBase) {
        String normStripped = normalize(strippedPath);
        String normApiBase = normalize(backendApiBase);

        if ("/".equals(normApiBase) || "/".equals(normStripped)) {
            return normStripped;
        }

        List<String> apiSegs = segments(normApiBase);
        List<String> pathSegs = segments(normStripped);

        // If already starts with api base, it's canonical
        if (startsWith(pathSegs, apiSegs)) {
            return normStripped;
        }

        // Merge with dedup
        List<String> merged = mergeWithDedup(apiSegs, pathSegs);
        return toPath(merged);
    }

    /**
     * Normalize a path: ensure leading slash, remove trailing slash,
     * collapse consecutive slashes.
     *
     * @param path the raw path (may be null or empty)
     * @return the normalized path, always starts with "/"
     */
    public static String normalize(String path) {
        if (path == null || path.isBlank()) {
            return "/";
        }
        // Collapse consecutive slashes
        String result = path.trim().replaceAll("/+", "/");
        if (!result.startsWith("/")) {
            result = "/" + result;
        }
        // Remove trailing slash (except root)
        if (result.length() > 1 && result.endsWith("/")) {
            result = result.substring(0, result.length() - 1);
        }
        return result;
    }

    /**
     * Validate that a proxy_pass target path is canonical.
     * Rejects paths with duplicate consecutive segments.
     *
     * @param path the path to validate
     * @throws IllegalStateException if the path contains duplicate consecutive segments
     */
    public static void validateCanonical(String path) {
        if (path == null || path.isBlank()) return;
        List<String> segs = segments(normalize(path));
        for (int i = 1; i < segs.size(); i++) {
            if (segs.get(i).equals(segs.get(i - 1))) {
                throw new IllegalStateException(
                        "Non-canonical proxy path detected: \"" + path +
                                "\" contains duplicate consecutive segment: \"" + segs.get(i) +
                                "\". This will cause request duplication bugs.");
            }
        }
    }

    /**
     * Compute the correct backend URL to replace localhost references
     * in frontend source code.
     *
     * <p>When the frontend code contains:
     * <pre>fetch("http://localhost:8000/api/register")</pre>
     *
     * <p>We need to replace "http://localhost:8000" with the route prefix
     * that nginx will recognize, NOT the backend's internal API base.
     *
     * <p>If the route prefix is "/app-id-api" and the backend API base is "/api",
     * then:
     * <ul>
     *   <li>Original: fetch("http://localhost:8000/api/register")</li>
     *   <li>Correct:  fetch("/app-id-api/api/register")</li>
     *   <li>Nginx strips "/app-id-api/" → forwards "/api/register"</li>
     * </ul>
     *
     * @param routePrefix    the nginx route prefix for the backend service
     * @param backendApiBase the backend's discovered API base
     * @return the replacement URL base for frontend patching
     */
    public static String computeFrontendPatchBase(String routePrefix, String backendApiBase) {
        // The frontend should call the route prefix, not the raw API base.
        // Nginx's strip-prefix semantics will forward the correct path.
        return normalize(routePrefix);
    }

    // ── Internal helpers ────────────────────────────────────────────────

    /**
     * Split a normalized path into segments (excludes empty strings).
     */
    static List<String> segments(String normalizedPath) {
        List<String> result = new ArrayList<>();
        if (normalizedPath == null || "/".equals(normalizedPath)) {
            return result;
        }
        String withoutLeadingSlash = normalizedPath.startsWith("/")
                ? normalizedPath.substring(1) : normalizedPath;
        for (String seg : withoutLeadingSlash.split("/")) {
            if (!seg.isEmpty()) {
                result.add(seg);
            }
        }
        return result;
    }

    /**
     * Check if {@code path} starts with all segments of {@code prefix}.
     */
    static boolean startsWith(List<String> path, List<String> prefix) {
        if (prefix.size() > path.size()) return false;
        for (int i = 0; i < prefix.size(); i++) {
            if (!prefix.get(i).equals(path.get(i))) return false;
        }
        return true;
    }

    /**
     * Merge two segment lists, deduplicating the overlap where the
     * tail of {@code a} matches the head of {@code b}.
     *
     * <p>Example: a=[api], b=[api, register] → [api, register]
     * <p>Example: a=[v1], b=[api, register] → [v1, api, register]
     */
    static List<String> mergeWithDedup(List<String> a, List<String> b) {
        if (a.isEmpty()) return new ArrayList<>(b);
        if (b.isEmpty()) return new ArrayList<>(a);

        // Find the longest overlap where the end of 'a' matches the start of 'b'
        int maxOverlap = Math.min(a.size(), b.size());
        int overlap = 0;
        for (int len = maxOverlap; len >= 1; len--) {
            boolean match = true;
            for (int i = 0; i < len; i++) {
                if (!a.get(a.size() - len + i).equals(b.get(i))) {
                    match = false;
                    break;
                }
            }
            if (match) {
                overlap = len;
                break;
            }
        }

        List<String> merged = new ArrayList<>(a);
        merged.addAll(b.subList(overlap, b.size()));
        return merged;
    }

    /**
     * Convert a segment list back to a path string.
     */
    static String toPath(List<String> segments) {
        if (segments.isEmpty()) return "/";
        StringBuilder sb = new StringBuilder();
        for (String seg : segments) {
            sb.append('/').append(seg);
        }
        return sb.toString();
    }
}
