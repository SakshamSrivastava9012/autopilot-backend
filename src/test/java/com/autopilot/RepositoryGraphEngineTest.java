package com.autopilot;

import com.autopilot.analyzer.model.ServiceConfig;
import com.autopilot.graph.*;
import com.autopilot.graph.detector.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class RepositoryGraphEngineTest {

    @Autowired
    private RepositoryGraphEngine repositoryGraphEngine;

    @Autowired
    private RepositoryGraphValidator repositoryGraphValidator;

    private ServiceConfig feService;
    private ServiceConfig beService;
    private ServiceConfig dbService;

    @BeforeEach
    public void setUp() {
        feService = new ServiceConfig();
        feService.setServiceId("svc_fe123456");
        feService.setDisplayName("frontend");
        feService.setFramework("react_vite");
        feService.setLanguage("javascript");
        feService.setRole("frontend");
        feService.setPath("/tmp/repo/frontend");

        beService = new ServiceConfig();
        beService.setServiceId("svc_be654321");
        beService.setDisplayName("backend");
        beService.setFramework("spring_boot");
        beService.setLanguage("java");
        beService.setRole("api");
        beService.setRequiresDatabase("postgres");
        beService.setPath("/tmp/repo/backend");

        dbService = new ServiceConfig();
        dbService.setServiceId("svc_db999999");
        dbService.setDisplayName("postgres-db");
        dbService.setFramework("postgresql");
        dbService.setLanguage("sql");
        dbService.setRole("database");
        dbService.setPath("/tmp/repo/db");
    }

    @Test
    public void testBuildGraphNodesAndEdges() {
        List<ServiceConfig> configs = List.of(feService, beService, dbService);
        RepositoryGraph graph = repositoryGraphEngine.build(configs);

        assertNotNull(graph);
        assertEquals(3, graph.getNodes().size());

        // Verify Nodes by serviceId
        Optional<RepositoryNode> feNode = graph.findNode("svc_fe123456");
        Optional<RepositoryNode> beNode = graph.findNode("svc_be654321");
        Optional<RepositoryNode> dbNode = graph.findNode("svc_db999999");

        assertTrue(feNode.isPresent());
        assertTrue(beNode.isPresent());
        assertTrue(dbNode.isPresent());

        assertEquals("frontend", feNode.get().getDisplayName());
        assertEquals("backend", beNode.get().getDisplayName());
        assertEquals("postgres-db", dbNode.get().getDisplayName());

        // Verify Edges
        List<RepositoryEdge> edges = graph.getEdges();
        assertFalse(edges.isEmpty());

        // Frontend should depend on Backend via API
        List<RepositoryNode> feDeps = graph.findDependencies("svc_fe123456");
        assertTrue(feDeps.stream().anyMatch(n -> n.getServiceId().equals("svc_be654321")));

        // Backend should depend on DB via DATABASE
        List<RepositoryNode> beDeps = graph.findDependencies("svc_be654321");
        assertTrue(beDeps.stream().anyMatch(n -> n.getServiceId().equals("svc_db999999")));
    }

    @Test
    public void testTopologicalOrderKahnAlgorithm() {
        List<ServiceConfig> configs = List.of(feService, beService, dbService);
        RepositoryGraph graph = repositoryGraphEngine.build(configs);

        List<RepositoryNode> order = graph.topologicalOrder();
        assertEquals(3, order.size());

        int dbIndex = -1, beIndex = -1, feIndex = -1;
        for (int i = 0; i < order.size(); i++) {
            if ("svc_db999999".equals(order.get(i).getServiceId())) dbIndex = i;
            if ("svc_be654321".equals(order.get(i).getServiceId())) beIndex = i;
            if ("svc_fe123456".equals(order.get(i).getServiceId())) feIndex = i;
        }

        assertTrue(dbIndex < beIndex, "Database must come before Backend in topological deployment order");
        assertTrue(beIndex < feIndex, "Backend must come before Frontend in topological deployment order");
    }

    @Test
    public void testFindDependents() {
        List<ServiceConfig> configs = List.of(feService, beService, dbService);
        RepositoryGraph graph = repositoryGraphEngine.build(configs);

        // Dependents of DB should include Backend
        List<RepositoryNode> dbDependents = graph.findDependents("svc_db999999");
        assertTrue(dbDependents.stream().anyMatch(n -> n.getServiceId().equals("svc_be654321")));

        // Dependents of Backend should include Frontend
        List<RepositoryNode> beDependents = graph.findDependents("svc_be654321");
        assertTrue(beDependents.stream().anyMatch(n -> n.getServiceId().equals("svc_fe123456")));
    }

    @Test
    public void testValidatorDetectsSelfDependency() {
        RepositoryNode node = RepositoryNode.builder().serviceId("svc_self").displayName("self").build();
        RepositoryEdge edge = RepositoryEdge.builder()
                .sourceServiceId("svc_self")
                .targetServiceId("svc_self")
                .dependencyType(DependencyType.API)
                .build();

        RepositoryGraph badGraph = new RepositoryGraph(List.of(node), List.of(edge));
        GraphValidationReport report = repositoryGraphValidator.validate(badGraph);

        assertFalse(report.isValid());
        assertTrue(report.getErrors().stream().anyMatch(e -> "SELF_DEPENDENCY".equals(e.getErrorCode())));
    }

    @Test
    public void testValidatorDetectsBrokenReference() {
        RepositoryNode node = RepositoryNode.builder().serviceId("svc_valid").displayName("valid").build();
        RepositoryEdge edge = RepositoryEdge.builder()
                .sourceServiceId("svc_valid")
                .targetServiceId("svc_ghost")
                .dependencyType(DependencyType.API)
                .build();

        RepositoryGraph badGraph = new RepositoryGraph(List.of(node), List.of(edge));
        GraphValidationReport report = repositoryGraphValidator.validate(badGraph);

        assertFalse(report.isValid());
        assertTrue(report.getErrors().stream().anyMatch(e -> "BROKEN_TARGET_REFERENCE".equals(e.getErrorCode())));
    }

    @Test
    public void testValidatorDetectsCircularDependency() {
        RepositoryNode n1 = RepositoryNode.builder().serviceId("svc_1").displayName("node1").build();
        RepositoryNode n2 = RepositoryNode.builder().serviceId("svc_2").displayName("node2").build();

        RepositoryEdge e1 = RepositoryEdge.builder().sourceServiceId("svc_1").targetServiceId("svc_2").dependencyType(DependencyType.API).build();
        RepositoryEdge e2 = RepositoryEdge.builder().sourceServiceId("svc_2").targetServiceId("svc_1").dependencyType(DependencyType.API).build();

        RepositoryGraph cycleGraph = new RepositoryGraph(List.of(n1, n2), List.of(e1, e2));
        GraphValidationReport report = repositoryGraphValidator.validate(cycleGraph);

        assertFalse(report.isValid());
        assertTrue(report.getErrors().stream().anyMatch(e -> "CIRCULAR_DEPENDENCY".equals(e.getErrorCode())));
    }
}
