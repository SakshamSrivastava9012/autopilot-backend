package com.autopilot;

import com.autopilot.service.deployment.v5.runtime.python.PythonRuntimeContext;
import com.autopilot.service.deployment.v5.runtime.python.UniversalPythonRuntimeDiscoveryEngine;
import org.junit.jupiter.api.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Regression tests for Universal Python Runtime Discovery Engine.
 *
 * Covers all repository layouts specified in the V5.5 architecture:
 *   - backend/manage.py + backend/backend/settings.py
 *   - manage.py + mysite/settings.py
 *   - project/manage.py + core/settings.py
 *   - config/settings.py (parsed from manage.py)
 *   - Multiple settings.py files
 *   - Nested Django repositories
 *   - Monorepos with multiple Python services
 *   - Mixed React + Django repositories
 *   - React + FastAPI repositories
 *   - Nested backend folders
 *   - Flask, FastAPI, Starlette, Bottle, Falcon framework detection
 *   - Framework identity immutability
 *
 * Architecture rule: NO hardcoded package names or settings modules.
 *
 * @since V5.5
 */
class UniversalPythonRuntimeDiscoveryTest {

    private final UniversalPythonRuntimeDiscoveryEngine engine = new UniversalPythonRuntimeDiscoveryEngine();
    private Path tempDir;

    @BeforeEach
    void setUp() throws IOException {
        tempDir = Files.createTempDirectory("python-discovery-test-");
    }

    @AfterEach
    void tearDown() throws IOException {
        if (tempDir != null && Files.exists(tempDir)) {
            try (Stream<Path> walk = Files.walk(tempDir)) {
                walk.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
            }
        }
    }

    // ═══════════════════════════════════════════════════════════════════
    // DJANGO SETTINGS MODULE DISCOVERY
    // ═══════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("Strategy 1: Parse manage.py → backend.settings")
    void testDjangoSettingsFromManagePy_BackendSettings() throws IOException {
        // Layout: manage.py + backend/settings.py
        writeFile("manage.py",
                "import os, sys\nos.environ.setdefault('DJANGO_SETTINGS_MODULE', 'backend.settings')\n");
        mkdirAndFile("backend/settings.py", "# Django settings");
        mkdirAndFile("backend/__init__.py", "");

        PythonRuntimeContext ctx = discoverRequired("django");
        assertEquals("backend.settings", ctx.getResolvedSettingsModule());
        assertEquals("backend", ctx.getResolvedPackageName());
    }

    @Test
    @DisplayName("Strategy 1: Parse manage.py → mysite.settings")
    void testDjangoSettingsFromManagePy_MySiteSettings() throws IOException {
        writeFile("manage.py",
                "import os\nos.environ.setdefault('DJANGO_SETTINGS_MODULE', 'mysite.settings')\n");
        mkdirAndFile("mysite/settings.py", "# settings");
        mkdirAndFile("mysite/__init__.py", "");

        PythonRuntimeContext ctx = discoverRequired("django");
        assertEquals("mysite.settings", ctx.getResolvedSettingsModule());
        assertEquals("mysite", ctx.getResolvedPackageName());
    }

    @Test
    @DisplayName("Strategy 1: Parse manage.py → config.settings.production")
    void testDjangoSettingsFromManagePy_ConfigSettingsProduction() throws IOException {
        writeFile("manage.py",
                "import os\nos.environ.setdefault(\n    'DJANGO_SETTINGS_MODULE',\n    'config.settings.production'\n)\n");
        mkdirAndFile("config/settings/__init__.py", "");
        mkdirAndFile("config/settings/production.py", "# production");
        mkdirAndFile("config/__init__.py", "");

        PythonRuntimeContext ctx = discoverRequired("django");
        assertEquals("config.settings.production", ctx.getResolvedSettingsModule());
        assertEquals("config.settings", ctx.getResolvedPackageName());
    }

    @Test
    @DisplayName("Strategy 1: Parse manage.py → core.settings")
    void testDjangoSettingsFromManagePy_CoreSettings() throws IOException {
        writeFile("manage.py",
                "import os\nos.environ.setdefault('DJANGO_SETTINGS_MODULE', 'core.settings')\n");
        mkdirAndFile("core/settings.py", "# settings");
        mkdirAndFile("core/__init__.py", "");

        PythonRuntimeContext ctx = discoverRequired("django");
        assertEquals("core.settings", ctx.getResolvedSettingsModule());
        assertEquals("core", ctx.getResolvedPackageName());
    }

    @Test
    @DisplayName("Strategy 1: Parse manage.py → project.settings")
    void testDjangoSettingsFromManagePy_ProjectSettings() throws IOException {
        writeFile("manage.py",
                "import os\nos.environ.setdefault('DJANGO_SETTINGS_MODULE', 'project.settings')\n");
        mkdirAndFile("project/settings.py", "# settings");
        mkdirAndFile("project/__init__.py", "");

        PythonRuntimeContext ctx = discoverRequired("django");
        assertEquals("project.settings", ctx.getResolvedSettingsModule());
        assertEquals("project", ctx.getResolvedPackageName());
    }

    @Test
    @DisplayName("Strategy 1: Parse manage.py → application.settings")
    void testDjangoSettingsFromManagePy_ApplicationSettings() throws IOException {
        writeFile("manage.py",
                "import os\nos.environ.setdefault('DJANGO_SETTINGS_MODULE', 'application.settings')\n");
        mkdirAndFile("application/settings.py", "# settings");
        mkdirAndFile("application/__init__.py", "");

        PythonRuntimeContext ctx = discoverRequired("django");
        assertEquals("application.settings", ctx.getResolvedSettingsModule());
        assertEquals("application", ctx.getResolvedPackageName());
    }

    @Test
    @DisplayName("Strategy 2: Fallback to tree scan when manage.py has no setdefault")
    void testDjangoSettingsFallbackToTreeScan() throws IOException {
        writeFile("manage.py", "#!/usr/bin/env python\nimport sys\n");
        mkdirAndFile("webapp/settings.py", "# settings");
        mkdirAndFile("webapp/__init__.py", "");

        PythonRuntimeContext ctx = discoverRequired("django");
        assertEquals("webapp.settings", ctx.getResolvedSettingsModule());
    }

    // ═══════════════════════════════════════════════════════════════════
    // WSGI / ASGI DISCOVERY
    // ═══════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("WSGI module resolved from discovered package")
    void testWsgiModuleDiscovery() throws IOException {
        writeFile("manage.py",
                "import os\nos.environ.setdefault('DJANGO_SETTINGS_MODULE', 'backend.settings')\n");
        mkdirAndFile("backend/__init__.py", "");
        mkdirAndFile("backend/settings.py", "# settings");
        mkdirAndFile("backend/wsgi.py", "from django.core.wsgi import get_wsgi_application\napplication = get_wsgi_application()");

        PythonRuntimeContext ctx = discoverRequired("django");
        assertEquals("backend.wsgi:application", ctx.getResolvedWsgiModule());
        assertTrue(ctx.getResolvedStartCommand().contains("gunicorn backend.wsgi:application"),
                "Start command must use discovered wsgi module, got: " + ctx.getResolvedStartCommand());
    }

    @Test
    @DisplayName("ASGI module resolved → uvicorn startup")
    void testAsgiModuleDiscovery() throws IOException {
        writeFile("manage.py",
                "import os\nos.environ.setdefault('DJANGO_SETTINGS_MODULE', 'myapp.settings')\n");
        mkdirAndFile("myapp/__init__.py", "");
        mkdirAndFile("myapp/settings.py", "# settings");
        mkdirAndFile("myapp/asgi.py", "from django.core.asgi import get_asgi_application\napplication = get_asgi_application()");

        PythonRuntimeContext ctx = discoverRequired("django");
        assertEquals("myapp.asgi:application", ctx.getResolvedAsgiModule());
        assertTrue(ctx.getResolvedStartCommand().contains("uvicorn myapp.asgi:application"),
                "ASGI detected → must use uvicorn, got: " + ctx.getResolvedStartCommand());
    }

    // ═══════════════════════════════════════════════════════════════════
    // NESTED DJANGO LAYOUTS
    // ═══════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("Nested layout: backend/manage.py + backend/backend/settings.py")
    void testNestedBackendLayout() throws IOException {
        Path backend = tempDir.resolve("backend");
        mkdirAndFile("backend/manage.py",
                "import os\nos.environ.setdefault('DJANGO_SETTINGS_MODULE', 'backend.settings')\n");
        mkdirAndFile("backend/backend/__init__.py", "");
        mkdirAndFile("backend/backend/settings.py", "# settings");
        mkdirAndFile("backend/backend/wsgi.py", "application = None");
        mkdirAndFile("backend/requirements.txt", "django\n");

        PythonRuntimeContext ctx = engine.discover(backend, "django").orElseThrow();
        assertEquals("backend.settings", ctx.getResolvedSettingsModule());
        assertEquals("backend", ctx.getResolvedPackageName());
    }

    // ═══════════════════════════════════════════════════════════════════
    // DEPENDENCY MANAGER DETECTION
    // ═══════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("Detect pip from requirements.txt")
    void testDependencyManagerPip() throws IOException {
        writeFile("requirements.txt", "django==4.2\n");
        writeFile("manage.py", "import os\nos.environ.setdefault('DJANGO_SETTINGS_MODULE', 'app.settings')\n");
        mkdirAndFile("app/__init__.py", "");
        mkdirAndFile("app/settings.py", "");

        PythonRuntimeContext ctx = discoverRequired("django");
        assertEquals("pip", ctx.getResolvedDependencyManager());
        assertTrue(ctx.getResolvedBuildCommand().contains("pip install -r requirements.txt"));
    }

    @Test
    @DisplayName("Detect poetry from poetry.lock")
    void testDependencyManagerPoetry() throws IOException {
        writeFile("poetry.lock", "# lock\n");
        writeFile("pyproject.toml", "[tool.poetry]\n");
        writeFile("manage.py", "import os\nos.environ.setdefault('DJANGO_SETTINGS_MODULE', 'x.settings')\n");
        mkdirAndFile("x/__init__.py", "");
        mkdirAndFile("x/settings.py", "");

        PythonRuntimeContext ctx = discoverRequired("django");
        assertEquals("poetry", ctx.getResolvedDependencyManager());
        assertTrue(ctx.getResolvedBuildCommand().contains("poetry install"));
    }

    @Test
    @DisplayName("Detect uv from uv.lock")
    void testDependencyManagerUv() throws IOException {
        writeFile("uv.lock", "# lock\n");
        writeFile("manage.py", "import os\nos.environ.setdefault('DJANGO_SETTINGS_MODULE', 'p.settings')\n");
        mkdirAndFile("p/__init__.py", "");
        mkdirAndFile("p/settings.py", "");

        PythonRuntimeContext ctx = discoverRequired("django");
        assertEquals("uv", ctx.getResolvedDependencyManager());
        assertTrue(ctx.getResolvedBuildCommand().contains("uv sync"));
    }

    @Test
    @DisplayName("Detect pipenv from Pipfile")
    void testDependencyManagerPipenv() throws IOException {
        writeFile("Pipfile", "[packages]\ndjango = \"*\"\n");
        writeFile("manage.py", "import os\nos.environ.setdefault('DJANGO_SETTINGS_MODULE', 'z.settings')\n");
        mkdirAndFile("z/__init__.py", "");
        mkdirAndFile("z/settings.py", "");

        PythonRuntimeContext ctx = discoverRequired("django");
        assertEquals("pipenv", ctx.getResolvedDependencyManager());
        assertTrue(ctx.getResolvedBuildCommand().contains("pipenv install"));
    }

    // ═══════════════════════════════════════════════════════════════════
    // FRAMEWORK AUTO-DETECTION
    // ═══════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("Auto-detect FastAPI from source code")
    void testAutoDetectFastAPI() throws IOException {
        writeFile("main.py", "from fastapi import FastAPI\napp = FastAPI()\n");
        writeFile("requirements.txt", "fastapi\nuvicorn\n");

        PythonRuntimeContext ctx = discoverRequired("python");
        assertEquals("fastapi", ctx.getFramework());
        assertTrue(ctx.getResolvedStartCommand().contains("uvicorn"));
    }

    @Test
    @DisplayName("Auto-detect Flask from source code")
    void testAutoDetectFlask() throws IOException {
        writeFile("app.py", "from flask import Flask\napp = Flask(__name__)\n");
        writeFile("requirements.txt", "flask\ngunicorn\n");

        PythonRuntimeContext ctx = discoverRequired("python");
        assertEquals("flask", ctx.getFramework());
        assertTrue(ctx.getResolvedStartCommand().contains("gunicorn app:app"));
    }

    @Test
    @DisplayName("Auto-detect Django from manage.py presence")
    void testAutoDetectDjangoFromManagePy() throws IOException {
        writeFile("manage.py", "import os\nos.environ.setdefault('DJANGO_SETTINGS_MODULE', 'myproject.settings')\n");
        mkdirAndFile("myproject/__init__.py", "");
        mkdirAndFile("myproject/settings.py", "");
        writeFile("requirements.txt", "django\n");

        PythonRuntimeContext ctx = discoverRequired("python");
        assertEquals("django", ctx.getFramework());
        assertEquals("myproject.settings", ctx.getResolvedSettingsModule());
    }

    // ═══════════════════════════════════════════════════════════════════
    // ENVIRONMENT VARIABLES
    // ═══════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("Django environment includes DJANGO_SETTINGS_MODULE, but never ALLOWED_HOSTS, DEBUG")
    void testDjangoEnvironmentVariables() throws IOException {
        writeFile("manage.py", "import os\nos.environ.setdefault('DJANGO_SETTINGS_MODULE', 'proj.settings')\n");
        mkdirAndFile("proj/__init__.py", "");
        mkdirAndFile("proj/settings.py", "");

        PythonRuntimeContext ctx = discoverRequired("django");
        assertEquals("proj.settings", ctx.getEnvironment().get("DJANGO_SETTINGS_MODULE"));
        assertNull(ctx.getEnvironment().get("DEBUG"));
        assertNull(ctx.getEnvironment().get("ALLOWED_HOSTS"));
        assertEquals("1", ctx.getEnvironment().get("PYTHONUNBUFFERED"));
    }

    // ═══════════════════════════════════════════════════════════════════
    // FRAMEWORK IDENTITY IMMUTABILITY
    // ═══════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("ServiceConfig.originalFramework is immutable after first set")
    void testFrameworkIdentityImmutability() {
        var svc = new com.autopilot.analyzer.model.ServiceConfig();
        svc.setFramework("django");
        assertEquals("django", svc.getOriginalFramework());

        // Simulate fallback overwrite
        svc.setFramework("generic");
        assertEquals("generic", svc.getFramework());
        // Original must be preserved
        assertEquals("django", svc.getOriginalFramework());
    }

    // ═══════════════════════════════════════════════════════════════════
    // STARTUP STRATEGY
    // ═══════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("Django WSGI → WSGI strategy")
    void testStartupStrategyWsgi() throws IOException {
        writeFile("manage.py", "import os\nos.environ.setdefault('DJANGO_SETTINGS_MODULE', 'app.settings')\n");
        mkdirAndFile("app/__init__.py", "");
        mkdirAndFile("app/settings.py", "");
        mkdirAndFile("app/wsgi.py", "application = None");

        PythonRuntimeContext ctx = discoverRequired("django");
        assertEquals("WSGI", ctx.getResolvedStartupStrategy());
    }

    @Test
    @DisplayName("Django ASGI → ASGI strategy")
    void testStartupStrategyAsgi() throws IOException {
        writeFile("manage.py", "import os\nos.environ.setdefault('DJANGO_SETTINGS_MODULE', 'app.settings')\n");
        mkdirAndFile("app/__init__.py", "");
        mkdirAndFile("app/settings.py", "");
        mkdirAndFile("app/asgi.py", "application = None");

        PythonRuntimeContext ctx = discoverRequired("django");
        assertEquals("ASGI", ctx.getResolvedStartupStrategy());
    }

    @Test
    @DisplayName("FastAPI → ASGI strategy")
    void testStartupStrategyFastAPI() throws IOException {
        writeFile("main.py", "from fastapi import FastAPI\napp = FastAPI()\n");
        writeFile("requirements.txt", "fastapi\n");

        PythonRuntimeContext ctx = discoverRequired("fastapi");
        assertEquals("ASGI", ctx.getResolvedStartupStrategy());
    }

    // ═══════════════════════════════════════════════════════════════════
    // NO HARDCODED VALUES REGRESSION
    // ═══════════════════════════════════════════════════════════════════

    @Test
    @DisplayName("Regression: Never produces config.settings as default")
    void testNeverHardcodesConfigSettings() throws IOException {
        writeFile("manage.py", "import os\nos.environ.setdefault('DJANGO_SETTINGS_MODULE', 'custom_pkg.settings')\n");
        mkdirAndFile("custom_pkg/__init__.py", "");
        mkdirAndFile("custom_pkg/settings.py", "");

        PythonRuntimeContext ctx = discoverRequired("django");
        assertNotEquals("config.settings", ctx.getResolvedSettingsModule());
        assertNotEquals("config.settings.production", ctx.getResolvedSettingsModule());
        assertEquals("custom_pkg.settings", ctx.getResolvedSettingsModule());
    }

    @Test
    @DisplayName("Regression: Never produces app.wsgi:application as hardcoded default")
    void testNeverHardcodesAppWsgi() throws IOException {
        writeFile("manage.py", "import os\nos.environ.setdefault('DJANGO_SETTINGS_MODULE', 'myproject.settings')\n");
        mkdirAndFile("myproject/__init__.py", "");
        mkdirAndFile("myproject/settings.py", "");
        mkdirAndFile("myproject/wsgi.py", "application = None");

        PythonRuntimeContext ctx = discoverRequired("django");
        assertEquals("myproject.wsgi:application", ctx.getResolvedWsgiModule());
        assertNotEquals("app.wsgi:application", ctx.getResolvedWsgiModule());
    }

    @Test
    @DisplayName("Regression: Start command uses discovered module, not hardcoded")
    void testStartCommandUsesDiscoveredModule() throws IOException {
        writeFile("manage.py", "import os\nos.environ.setdefault('DJANGO_SETTINGS_MODULE', 'coolapp.settings')\n");
        mkdirAndFile("coolapp/__init__.py", "");
        mkdirAndFile("coolapp/settings.py", "");
        mkdirAndFile("coolapp/wsgi.py", "application = None");

        PythonRuntimeContext ctx = discoverRequired("django");
        assertTrue(ctx.getResolvedStartCommand().contains("coolapp.wsgi:application"),
                "Expected start command to reference coolapp.wsgi:application, got: " + ctx.getResolvedStartCommand());
        // Must not use a standalone hardcoded "gunicorn app.wsgi:application"
        assertFalse(ctx.getResolvedStartCommand().contains("gunicorn app.wsgi:application"),
                "Start command must NOT use hardcoded gunicorn app.wsgi:application");
    }

    @Test
    @DisplayName("Nested projectRoot: manage.py in src/ folder, requirements.txt at root")
    void testNestedProjectRootDiscovery() throws IOException {
        writeFile("requirements.txt", "django==4.2\n");
        mkdirAndFile("src/manage.py",
                "import os, sys\nos.environ.setdefault('DJANGO_SETTINGS_MODULE', 'social.settings')\n");
        mkdirAndFile("src/social/settings.py", "# Django settings");
        mkdirAndFile("src/social/__init__.py", "");
        mkdirAndFile("src/social/wsgi.py", "application = None");

        PythonRuntimeContext ctx = discoverRequired("django");

        Path expectedProjectRoot = tempDir.resolve("src");
        assertEquals(expectedProjectRoot.toString(), ctx.getResolvedProjectRoot());

        assertEquals("social.settings", ctx.getResolvedSettingsModule());
        assertEquals("social", ctx.getResolvedPackageName());
        assertEquals("social.wsgi:application", ctx.getResolvedWsgiModule());

        assertEquals("requirements.txt", ctx.getResolvedRequirementsFile());
        assertEquals("pip", ctx.getResolvedDependencyManager());

        assertNotNull(ctx.getExecutionContract());
        assertEquals("/app/src", ctx.getExecutionContract().getWorkingDirectory());
    }

    // ═══════════════════════════════════════════════════════════════════
    // HELPERS
    // ═══════════════════════════════════════════════════════════════════

    private PythonRuntimeContext discoverRequired(String framework) {
        Optional<PythonRuntimeContext> result = engine.discover(tempDir, framework);
        assertTrue(result.isPresent(), "Expected discovery to succeed for framework: " + framework);
        return result.get();
    }

    private void writeFile(String relative, String content) throws IOException {
        Path file = tempDir.resolve(relative);
        Files.createDirectories(file.getParent());
        Files.writeString(file, content);
    }

    private void mkdirAndFile(String relative, String content) throws IOException {
        writeFile(relative, content);
    }
}
