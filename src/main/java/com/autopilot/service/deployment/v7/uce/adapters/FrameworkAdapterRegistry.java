package com.autopilot.service.deployment.v7.uce.adapters;

import java.util.ArrayList;
import java.util.List;

public class FrameworkAdapterRegistry {
    private static final List<FrameworkAdapter> ADAPTERS = new ArrayList<>();

    static {
        // Java
        ADAPTERS.add(new JavaFrameworkAdapters.SpringBootAdapter());
        ADAPTERS.add(new JavaFrameworkAdapters.MicronautAdapter());
        ADAPTERS.add(new JavaFrameworkAdapters.QuarkusAdapter());

        // Python
        ADAPTERS.add(new PythonFrameworkAdapters.DjangoAdapter());
        ADAPTERS.add(new PythonFrameworkAdapters.FastAPIAdapter());
        ADAPTERS.add(new PythonFrameworkAdapters.FlaskAdapter());

        // Node
        ADAPTERS.add(new NodeFrameworkAdapters.ExpressAdapter());
        ADAPTERS.add(new NodeFrameworkAdapters.NestAdapter());
        ADAPTERS.add(new NodeFrameworkAdapters.KoaAdapter());
        ADAPTERS.add(new NodeFrameworkAdapters.HonoAdapter());

        // Go
        ADAPTERS.add(new GoFrameworkAdapters.GinAdapter());
        ADAPTERS.add(new GoFrameworkAdapters.FiberAdapter());
        ADAPTERS.add(new GoFrameworkAdapters.EchoAdapter());
        ADAPTERS.add(new GoFrameworkAdapters.ChiAdapter());

        // Rust
        ADAPTERS.add(new RustFrameworkAdapters.AxumAdapter());
        ADAPTERS.add(new RustFrameworkAdapters.ActixAdapter());
        ADAPTERS.add(new RustFrameworkAdapters.RocketAdapter());

        // PHP
        ADAPTERS.add(new PhpFrameworkAdapters.LaravelAdapter());
        ADAPTERS.add(new PhpFrameworkAdapters.SymfonyAdapter());

        // .NET
        ADAPTERS.add(new DotNetFrameworkAdapters.ASPNetAdapter());

        // Ruby/Elixir
        ADAPTERS.add(new RubyFrameworkAdapters.RailsAdapter());
        ADAPTERS.add(new RubyFrameworkAdapters.PhoenixAdapter());
    }

    public static FrameworkAdapter getAdapter(String frameworkName) {
        if (frameworkName == null) return null;
        for (FrameworkAdapter adapter : ADAPTERS) {
            if (adapter.supports(frameworkName)) {
                return adapter;
            }
        }
        return null; // or a GenericAdapter if needed
    }
}
