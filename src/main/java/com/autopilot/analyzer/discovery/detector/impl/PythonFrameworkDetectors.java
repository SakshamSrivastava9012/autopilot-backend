package com.autopilot.analyzer.discovery.detector.impl;

import com.autopilot.analyzer.discovery.detector.DiscoveryUtils;
import com.autopilot.analyzer.discovery.detector.UniversalFrameworkDetector;
import com.autopilot.analyzer.discovery.model.ServiceCandidate;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;

@Component
class DjangoDetector implements UniversalFrameworkDetector {
    @Override public String getDetectorName() { return "DJANGO"; }

    @Override
    public boolean supports(Path directory, Path repositoryRoot) {
        if (DiscoveryUtils.hasFile(directory, "manage.py")) return true;
        if (DiscoveryUtils.hasFile(directory, "wsgi.py")) return true;
        if (DiscoveryUtils.hasFile(directory, "asgi.py")) return true;

        return DiscoveryUtils.fileContains(directory, "requirements.txt", "django")
                || DiscoveryUtils.fileContains(directory, "pyproject.toml", "django")
                || DiscoveryUtils.fileContains(directory, "Pipfile", "django")
                || DiscoveryUtils.fileContains(directory, ".env", "DJANGO_SETTINGS_MODULE");
    }

    @Override
    public Optional<ServiceCandidate> detect(Path directory, Path repositoryRoot) {
        if (!supports(directory, repositoryRoot)) return Optional.empty();

        int confidence = DiscoveryUtils.hasFile(directory, "manage.py") ? 100 : 90;
        return Optional.of(ServiceCandidate.builder()
                .serviceRoot(directory)
                .repositoryRoot(repositoryRoot)
                .framework("django")
                .language("python")
                .runtime("3.10")
                .role("api")
                .confidence(confidence)
                .buildCommand("pip install -r requirements.txt || poetry install")
                .startCommand("python manage.py runserver 0.0.0.0:8000 || gunicorn --bind 0.0.0.0:8000 wsgi:application")
                .containerPort(8000)
                .healthCheckPath("/admin/login/")
                .metadata(Map.of("hasManagePy", String.valueOf(DiscoveryUtils.hasFile(directory, "manage.py"))))
                .build());
    }
}

@Component
class FlaskDetector implements UniversalFrameworkDetector {
    @Override public String getDetectorName() { return "FLASK"; }

    @Override
    public boolean supports(Path directory, Path repositoryRoot) {
        if (DiscoveryUtils.fileContains(directory, "requirements.txt", "flask") ||
            DiscoveryUtils.fileContains(directory, "pyproject.toml", "flask")) {
            return !DiscoveryUtils.hasFile(directory, "manage.py"); // Don't match Django projects
        }
        return false;
    }

    @Override
    public Optional<ServiceCandidate> detect(Path directory, Path repositoryRoot) {
        if (!supports(directory, repositoryRoot)) return Optional.empty();

        return Optional.of(ServiceCandidate.builder()
                .serviceRoot(directory)
                .repositoryRoot(repositoryRoot)
                .framework("flask")
                .language("python")
                .runtime("3.10")
                .role("api")
                .confidence(90)
                .buildCommand("pip install -r requirements.txt")
                .startCommand("python app.py || flask run --host=0.0.0.0 --port=5000")
                .containerPort(5000)
                .healthCheckPath("/health")
                .metadata(Map.of("detector", "FlaskDetector"))
                .build());
    }
}

@Component
class FastAPIDetector implements UniversalFrameworkDetector {
    @Override public String getDetectorName() { return "FASTAPI"; }

    @Override
    public boolean supports(Path directory, Path repositoryRoot) {
        return DiscoveryUtils.fileContains(directory, "requirements.txt", "fastapi")
                || DiscoveryUtils.fileContains(directory, "pyproject.toml", "fastapi")
                || DiscoveryUtils.fileContains(directory, "Pipfile", "fastapi");
    }

    @Override
    public Optional<ServiceCandidate> detect(Path directory, Path repositoryRoot) {
        if (!supports(directory, repositoryRoot)) return Optional.empty();

        return Optional.of(ServiceCandidate.builder()
                .serviceRoot(directory)
                .repositoryRoot(repositoryRoot)
                .framework("fastapi")
                .language("python")
                .runtime("3.10")
                .role("api")
                .confidence(95)
                .buildCommand("pip install -r requirements.txt")
                .startCommand("uvicorn main:app --host 0.0.0.0 --port 8000")
                .containerPort(8000)
                .healthCheckPath("/docs")
                .metadata(Map.of("detector", "FastAPIDetector"))
                .build());
    }
}

@Component
class StarletteDetector implements UniversalFrameworkDetector {
    @Override public String getDetectorName() { return "STARLETTE"; }

    @Override
    public boolean supports(Path directory, Path repositoryRoot) {
        return !DiscoveryUtils.fileContains(directory, "requirements.txt", "fastapi")
                && (DiscoveryUtils.fileContains(directory, "requirements.txt", "starlette")
                || DiscoveryUtils.fileContains(directory, "pyproject.toml", "starlette")
                || DiscoveryUtils.fileContains(directory, "Pipfile", "starlette"));
    }

    @Override
    public Optional<ServiceCandidate> detect(Path directory, Path repositoryRoot) {
        if (!supports(directory, repositoryRoot)) return Optional.empty();
        return PythonDetectorFactory.pythonApi(directory, repositoryRoot, "starlette", 90, "uvicorn main:app --host 0.0.0.0 --port 8000");
    }
}

@Component
class QuartDetector implements UniversalFrameworkDetector {
    @Override public String getDetectorName() { return "QUART"; }

    @Override
    public boolean supports(Path directory, Path repositoryRoot) {
        return DiscoveryUtils.fileContains(directory, "requirements.txt", "quart")
                || DiscoveryUtils.fileContains(directory, "pyproject.toml", "quart")
                || DiscoveryUtils.fileContains(directory, "Pipfile", "quart");
    }

    @Override
    public Optional<ServiceCandidate> detect(Path directory, Path repositoryRoot) {
        if (!supports(directory, repositoryRoot)) return Optional.empty();
        return PythonDetectorFactory.pythonApi(directory, repositoryRoot, "quart", 90, "uvicorn app:app --host 0.0.0.0 --port 5000");
    }
}

@Component
class FalconDetector implements UniversalFrameworkDetector {
    @Override public String getDetectorName() { return "FALCON"; }

    @Override
    public boolean supports(Path directory, Path repositoryRoot) {
        return DiscoveryUtils.fileContains(directory, "requirements.txt", "falcon")
                || DiscoveryUtils.fileContains(directory, "pyproject.toml", "falcon")
                || DiscoveryUtils.fileContains(directory, "Pipfile", "falcon");
    }

    @Override
    public Optional<ServiceCandidate> detect(Path directory, Path repositoryRoot) {
        if (!supports(directory, repositoryRoot)) return Optional.empty();
        return PythonDetectorFactory.pythonApi(directory, repositoryRoot, "falcon", 90, "gunicorn app:app --bind 0.0.0.0:8000");
    }
}

@Component
class BottleDetector implements UniversalFrameworkDetector {
    @Override public String getDetectorName() { return "BOTTLE"; }

    @Override
    public boolean supports(Path directory, Path repositoryRoot) {
        return DiscoveryUtils.fileContains(directory, "requirements.txt", "bottle")
                || DiscoveryUtils.fileContains(directory, "pyproject.toml", "bottle")
                || DiscoveryUtils.fileContains(directory, "Pipfile", "bottle");
    }

    @Override
    public Optional<ServiceCandidate> detect(Path directory, Path repositoryRoot) {
        if (!supports(directory, repositoryRoot)) return Optional.empty();
        return PythonDetectorFactory.pythonApi(directory, repositoryRoot, "bottle", 90, "python app.py");
    }
}

@Component
class PyramidDetector implements UniversalFrameworkDetector {
    @Override public String getDetectorName() { return "PYRAMID"; }

    @Override
    public boolean supports(Path directory, Path repositoryRoot) {
        return DiscoveryUtils.fileContains(directory, "requirements.txt", "pyramid")
                || DiscoveryUtils.fileContains(directory, "pyproject.toml", "pyramid")
                || DiscoveryUtils.fileContains(directory, "Pipfile", "pyramid");
    }

    @Override
    public Optional<ServiceCandidate> detect(Path directory, Path repositoryRoot) {
        if (!supports(directory, repositoryRoot)) return Optional.empty();
        return PythonDetectorFactory.pythonApi(directory, repositoryRoot, "pyramid", 90, "gunicorn app:app --bind 0.0.0.0:8000");
    }
}

@Component
class TornadoDetector implements UniversalFrameworkDetector {
    @Override public String getDetectorName() { return "TORNADO"; }

    @Override
    public boolean supports(Path directory, Path repositoryRoot) {
        return DiscoveryUtils.fileContains(directory, "requirements.txt", "tornado")
                || DiscoveryUtils.fileContains(directory, "pyproject.toml", "tornado")
                || DiscoveryUtils.fileContains(directory, "Pipfile", "tornado");
    }

    @Override
    public Optional<ServiceCandidate> detect(Path directory, Path repositoryRoot) {
        if (!supports(directory, repositoryRoot)) return Optional.empty();
        return PythonDetectorFactory.pythonApi(directory, repositoryRoot, "tornado", 90, "python app.py");
    }
}

@Component
class GenericPythonDetector implements UniversalFrameworkDetector {
    @Override public String getDetectorName() { return "GENERIC_PYTHON"; }

    @Override
    public boolean supports(Path directory, Path repositoryRoot) {
        return !DiscoveryUtils.hasFile(directory, "manage.py")
                && DiscoveryUtils.hasAnyFile(directory, "requirements.txt", "pyproject.toml", "Pipfile", "poetry.lock", "uv.lock")
                && !DiscoveryUtils.fileContains(directory, "requirements.txt", "django")
                && !DiscoveryUtils.fileContains(directory, "requirements.txt", "flask")
                && !DiscoveryUtils.fileContains(directory, "requirements.txt", "fastapi")
                && !DiscoveryUtils.fileContains(directory, "requirements.txt", "starlette");
    }

    @Override
    public Optional<ServiceCandidate> detect(Path directory, Path repositoryRoot) {
        if (!supports(directory, repositoryRoot)) return Optional.empty();
        return PythonDetectorFactory.pythonApi(directory, repositoryRoot, "python", 70, "python app.py || python main.py");
    }
}

final class PythonDetectorFactory {
    private PythonDetectorFactory() {}

    static Optional<ServiceCandidate> pythonApi(Path directory, Path repositoryRoot, String framework,
                                                        int confidence, String startCommand) {
        return Optional.of(ServiceCandidate.builder()
                .serviceRoot(directory)
                .repositoryRoot(repositoryRoot)
                .framework(framework)
                .language("python")
                .runtime("3.10")
                .role("api")
                .confidence(confidence)
                .buildCommand("pip install -r requirements.txt || pip install .")
                .startCommand(startCommand)
                .containerPort(framework.equals("flask") || framework.equals("quart") || framework.equals("bottle") ? 5000 : 8000)
                .healthCheckPath(framework.equals("fastapi") ? "/docs" : "/")
                .metadata(Map.of("detector", framework + "Detector"))
                .build());
    }
}
