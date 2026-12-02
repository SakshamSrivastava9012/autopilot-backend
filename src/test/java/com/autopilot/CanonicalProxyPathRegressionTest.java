package com.autopilot;

import com.autopilot.service.infrastructure.CanonicalProxyPath;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive regression tests for the canonical proxy path routing fix.
 *
 * <p>This test class verifies that the routing pipeline never produces
 * duplicate path segments (e.g. /api/api/register) when joining:
 * <ul>
 *   <li>The nginx route prefix (e.g. /app-id-api)</li>
 *   <li>The backend's discovered API base (e.g. /api)</li>
 *   <li>The incoming request path (e.g. /api/register)</li>
 * </ul>
 *
 * <p>Root cause: The FrontendPatcherService was replacing localhost URLs
 * with the BackendContract's discovered apiBasePath ("/api") instead of
 * the nginx route prefix ("/app-id-api"). This caused:
 * <pre>
 *   fetch("http://localhost:8000/api/register")
 *   → fetch("/api/api/register")   ← BUG: double /api
 * </pre>
 */
public class CanonicalProxyPathRegressionTest {

    // ═══════════════════════════════════════════════════════════════════
    // 1. joinProxyPath — the core algorithm
    // ═══════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("Primary bug: routePrefix=/app-api, backendApi=/api, request=/api/register → /api/register NOT /api/api/register")
    public void testPrimaryBug_DjangoApiRegister() {
        String result = CanonicalProxyPath.joinProxyPath("/app-api", "/api", "/api/register");
        assertEquals("/api/register", result,
                "CRITICAL: Must be /api/register, NOT /api/api/register");
    }

    @Test
    @DisplayName("Request path already contains API base — no duplication")
    public void testRequestAlreadyContainsApiBase() {
        String result = CanonicalProxyPath.joinProxyPath("/app-api", "/api", "/api/users");
        assertEquals("/api/users", result);
    }

    @Test
    @DisplayName("Request path does NOT contain API base — prepend it")
    public void testRequestMissingApiBase() {
        String result = CanonicalProxyPath.joinProxyPath("/app-api", "/api", "/users");
        assertEquals("/api/users", result);
    }

    @Test
    @DisplayName("Root request path '/'")
    public void testRootRequestPath() {
        String result = CanonicalProxyPath.joinProxyPath("/app-api", "/api", "/");
        assertEquals("/api", result);
    }

    @Test
    @DisplayName("Root API base '/'")
    public void testRootApiBase() {
        String result = CanonicalProxyPath.joinProxyPath("/app-api", "/", "/register");
        assertEquals("/register", result);
    }

    @Test
    @DisplayName("Empty API base")
    public void testEmptyApiBase() {
        String result = CanonicalProxyPath.joinProxyPath("/app-api", "", "/register");
        assertEquals("/register", result);
    }

    @Test
    @DisplayName("Null API base")
    public void testNullApiBase() {
        String result = CanonicalProxyPath.joinProxyPath("/app-api", null, "/register");
        assertEquals("/register", result);
    }

    @Test
    @DisplayName("API base '/api' with request '/api'")
    public void testApiBaseMatchesRequestExactly() {
        String result = CanonicalProxyPath.joinProxyPath("/app-api", "/api", "/api");
        assertEquals("/api", result);
    }

    @Test
    @DisplayName("API base '/api/' with trailing slash")
    public void testApiBaseTrailingSlash() {
        String result = CanonicalProxyPath.joinProxyPath("/app-api", "/api/", "/api/register");
        assertEquals("/api/register", result);
    }

    // ═══════════════════════════════════════════════════════════════════
    // 2. Version prefix paths — /v1, /v1/api, etc.
    // ═══════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("Version prefix: /v1 API base with /v1/users request")
    public void testVersionPrefixV1() {
        String result = CanonicalProxyPath.joinProxyPath("/app-api", "/v1", "/v1/users");
        assertEquals("/v1/users", result);
    }

    @Test
    @DisplayName("Version prefix: /v1/api API base with /v1/api/register request")
    public void testVersionPrefixV1Api() {
        String result = CanonicalProxyPath.joinProxyPath("/app-api", "/v1/api", "/v1/api/register");
        assertEquals("/v1/api/register", result);
    }

    @Test
    @DisplayName("Version prefix: /v1/api API base with /register request (needs prepend)")
    public void testVersionPrefixV1ApiNeedsPrepend() {
        String result = CanonicalProxyPath.joinProxyPath("/app-api", "/v1/api", "/register");
        assertEquals("/v1/api/register", result);
    }

    @Test
    @DisplayName("Deep version prefix: /api/v2 with /api/v2/users")
    public void testDeepVersionPrefix() {
        String result = CanonicalProxyPath.joinProxyPath("/app-api", "/api/v2", "/api/v2/users");
        assertEquals("/api/v2/users", result);
    }

    // ═══════════════════════════════════════════════════════════════════
    // 3. Empty context path
    // ═══════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("Empty context path: backend at root")
    public void testEmptyContextPath() {
        String result = CanonicalProxyPath.joinProxyPath("/app-api", "", "/register");
        assertEquals("/register", result);
    }

    @Test
    @DisplayName("Empty context path with /api in request")
    public void testEmptyContextPathWithApiInRequest() {
        String result = CanonicalProxyPath.joinProxyPath("/app-api", "", "/api/register");
        assertEquals("/api/register", result);
    }

    // ═══════════════════════════════════════════════════════════════════
    // 4. normalize() — slash handling
    // ═══════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("Normalize: null → /")
    public void testNormalizeNull() {
        assertEquals("/", CanonicalProxyPath.normalize(null));
    }

    @Test
    @DisplayName("Normalize: empty → /")
    public void testNormalizeEmpty() {
        assertEquals("/", CanonicalProxyPath.normalize(""));
    }

    @Test
    @DisplayName("Normalize: '/' → /")
    public void testNormalizeRoot() {
        assertEquals("/", CanonicalProxyPath.normalize("/"));
    }

    @Test
    @DisplayName("Normalize: '//' → /")
    public void testNormalizeDoubleSlash() {
        assertEquals("/", CanonicalProxyPath.normalize("//"));
    }

    @Test
    @DisplayName("Normalize: '/api/' → /api")
    public void testNormalizeTrailingSlash() {
        assertEquals("/api", CanonicalProxyPath.normalize("/api/"));
    }

    @Test
    @DisplayName("Normalize: 'api' → /api (prepend slash)")
    public void testNormalizeMissingSlash() {
        assertEquals("/api", CanonicalProxyPath.normalize("api"));
    }

    @Test
    @DisplayName("Normalize: '/api//register' → /api/register (collapse double slash)")
    public void testNormalizeCollapseSlash() {
        assertEquals("/api/register", CanonicalProxyPath.normalize("/api//register"));
    }

    @Test
    @DisplayName("Normalize: '///api///register///' → /api/register")
    public void testNormalizeMultipleSlashes() {
        assertEquals("/api/register", CanonicalProxyPath.normalize("///api///register///"));
    }

    // ═══════════════════════════════════════════════════════════════════
    // 5. validateCanonical() — duplicate segment detection
    // ═══════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("validateCanonical: /api/register — passes")
    public void testValidateCanonical_Valid() {
        assertDoesNotThrow(() -> CanonicalProxyPath.validateCanonical("/api/register"));
    }

    @Test
    @DisplayName("validateCanonical: /api/api/register — throws")
    public void testValidateCanonical_DuplicateApi() {
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> CanonicalProxyPath.validateCanonical("/api/api/register"));
        assertTrue(ex.getMessage().contains("duplicate consecutive segment"));
        assertTrue(ex.getMessage().contains("api"));
    }

    @Test
    @DisplayName("validateCanonical: /v1/v1/users — throws")
    public void testValidateCanonical_DuplicateV1() {
        assertThrows(IllegalStateException.class,
                () -> CanonicalProxyPath.validateCanonical("/v1/v1/users"));
    }

    @Test
    @DisplayName("validateCanonical: / — passes (root)")
    public void testValidateCanonical_Root() {
        assertDoesNotThrow(() -> CanonicalProxyPath.validateCanonical("/"));
    }

    @Test
    @DisplayName("validateCanonical: null — passes (empty)")
    public void testValidateCanonical_Null() {
        assertDoesNotThrow(() -> CanonicalProxyPath.validateCanonical(null));
    }

    @Test
    @DisplayName("validateCanonical: /api/users/api — passes (non-consecutive)")
    public void testValidateCanonical_NonConsecutiveDuplicate() {
        assertDoesNotThrow(() -> CanonicalProxyPath.validateCanonical("/api/users/api"));
    }

    // ═══════════════════════════════════════════════════════════════════
    // 6. computeFrontendPatchBase() — frontend URL replacement
    // ═══════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("Frontend patch base: uses route prefix, not API base")
    public void testComputeFrontendPatchBase() {
        String result = CanonicalProxyPath.computeFrontendPatchBase("/app-id-api", "/api");
        assertEquals("/app-id-api", result);
    }

    @Test
    @DisplayName("Frontend patch base: normalizes route prefix")
    public void testComputeFrontendPatchBase_Normalize() {
        String result = CanonicalProxyPath.computeFrontendPatchBase("/app-id-api/", "/api");
        assertEquals("/app-id-api", result);
    }

    // ═══════════════════════════════════════════════════════════════════
    // 7. resolveStrippedPath() — post-nginx-strip validation
    // ═══════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("resolveStrippedPath: /api/register with apiBase=/api → /api/register")
    public void testResolveStrippedPath_AlreadyCorrect() {
        String result = CanonicalProxyPath.resolveStrippedPath("/api/register", "/api");
        assertEquals("/api/register", result);
    }

    @Test
    @DisplayName("resolveStrippedPath: /register with apiBase=/api → /api/register")
    public void testResolveStrippedPath_MissingApiBase() {
        String result = CanonicalProxyPath.resolveStrippedPath("/register", "/api");
        assertEquals("/api/register", result);
    }

    @Test
    @DisplayName("resolveStrippedPath: /register with apiBase=/ → /register")
    public void testResolveStrippedPath_RootApiBase() {
        String result = CanonicalProxyPath.resolveStrippedPath("/register", "/");
        assertEquals("/register", result);
    }

    // ═══════════════════════════════════════════════════════════════════
    // 8. End-to-end routing scenarios
    // ═══════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("E2E: Django with /api prefix — full flow")
    public void testE2E_Django() {
        // BackendContract discovers apiBasePath="/api"
        // Route prefix allocated: "/app-abc123-api"
        // Browser fetch("/api/register") → runtime resolver → "/app-abc123-api/api/register"
        // Nginx strips "/app-abc123-api/" → sends "/api/register" to Django
        // joinProxyPath validates this is canonical

        String routePrefix = "/app-abc123-api";
        String backendApiBase = "/api";

        // Simulate what the runtime resolver does:
        // fetch("/api/register") → classified as API → prepend route prefix
        String browserRequest = "/api/register";
        String resolverOutput = routePrefix + browserRequest; // "/app-abc123-api/api/register"

        // Simulate nginx strip-prefix: remove route prefix
        String nginxStripped = resolverOutput.substring(routePrefix.length()); // "/api/register"

        // Validate the backend receives canonical path
        String backendReceives = CanonicalProxyPath.joinProxyPath(routePrefix, backendApiBase, nginxStripped);
        assertEquals("/api/register", backendReceives);
        assertDoesNotThrow(() -> CanonicalProxyPath.validateCanonical(backendReceives));
    }

    @Test
    @DisplayName("E2E: FastAPI with /api/v1 prefix — full flow")
    public void testE2E_FastAPI() {
        String routePrefix = "/app-xyz-api";
        String backendApiBase = "/api/v1";

        String browserRequest = "/api/v1/items";
        String nginxStripped = browserRequest;

        String backendReceives = CanonicalProxyPath.joinProxyPath(routePrefix, backendApiBase, nginxStripped);
        assertEquals("/api/v1/items", backendReceives);
        assertDoesNotThrow(() -> CanonicalProxyPath.validateCanonical(backendReceives));
    }

    @Test
    @DisplayName("E2E: Flask with no prefix (root) — full flow")
    public void testE2E_FlaskRoot() {
        String routePrefix = "/app-flask-api";
        String backendApiBase = "/";

        String browserRequest = "/users/123";
        String nginxStripped = browserRequest;

        String backendReceives = CanonicalProxyPath.joinProxyPath(routePrefix, backendApiBase, nginxStripped);
        assertEquals("/users/123", backendReceives);
        assertDoesNotThrow(() -> CanonicalProxyPath.validateCanonical(backendReceives));
    }

    @Test
    @DisplayName("E2E: Spring Boot with /api prefix — full flow")
    public void testE2E_SpringBoot() {
        String routePrefix = "/app-spring-api";
        String backendApiBase = "/api";

        String browserRequest = "/api/auth/login";
        String nginxStripped = browserRequest;

        String backendReceives = CanonicalProxyPath.joinProxyPath(routePrefix, backendApiBase, nginxStripped);
        assertEquals("/api/auth/login", backendReceives);
        assertDoesNotThrow(() -> CanonicalProxyPath.validateCanonical(backendReceives));
    }

    @Test
    @DisplayName("E2E: Express with empty base — frontend patch correctness")
    public void testE2E_FrontendPatchCorrectness() {
        // Simulate what the old code did (BUG):
        //   patchBackendUrls(projectPath, apiBasePath="/api")
        //   "http://localhost:8000/api/register" → "/api/api/register" ← BUG!
        //
        // Simulate what the new code does (FIX):
        //   patchBackendUrls(projectPath, computeFrontendPatchBase("/app-id-api", "/api"))
        //   "http://localhost:8000/api/register" → "/app-id-api/api/register" ← CORRECT

        String routePrefix = "/app-id-api";
        String backendApiBase = "/api";
        String patchBase = CanonicalProxyPath.computeFrontendPatchBase(routePrefix, backendApiBase);

        // OLD BUG: replacement was "/api"
        String oldResult = "/api" + "/api/register";  // /api/api/register — WRONG!
        assertThrows(IllegalStateException.class,
                () -> CanonicalProxyPath.validateCanonical(oldResult),
                "The old behavior MUST be detected as non-canonical");

        // NEW FIX: replacement is the route prefix
        String newResult = patchBase + "/api/register"; // /app-id-api/api/register — CORRECT
        assertDoesNotThrow(() -> CanonicalProxyPath.validateCanonical(newResult));

        // After nginx strips "/app-id-api/":
        String nginxStripped = newResult.substring(routePrefix.length()); // /api/register
        assertEquals("/api/register", nginxStripped);
    }

    // ═══════════════════════════════════════════════════════════════════
    // 9. Edge cases and boundary conditions
    // ═══════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("Edge: all three inputs null")
    public void testAllNull() {
        String result = CanonicalProxyPath.joinProxyPath(null, null, null);
        assertEquals("/", result);
    }

    @Test
    @DisplayName("Edge: all three inputs empty")
    public void testAllEmpty() {
        String result = CanonicalProxyPath.joinProxyPath("", "", "");
        assertEquals("/", result);
    }

    @Test
    @DisplayName("Edge: long path with multiple segments")
    public void testLongPath() {
        String result = CanonicalProxyPath.joinProxyPath(
                "/app-api", "/api/v2", "/api/v2/organizations/123/members/456");
        assertEquals("/api/v2/organizations/123/members/456", result);
    }

    @Test
    @DisplayName("Edge: path with query string segments (treated literally)")
    public void testPathSegmentsOnly() {
        // CanonicalProxyPath only deals with path segments, not query strings
        String result = CanonicalProxyPath.joinProxyPath("/app-api", "/api", "/api/search");
        assertEquals("/api/search", result);
    }
}
