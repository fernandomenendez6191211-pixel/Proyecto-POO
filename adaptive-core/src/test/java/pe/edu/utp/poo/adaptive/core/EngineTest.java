package pe.edu.utp.poo.adaptive.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.edu.utp.poo.adaptive.api.PhysicsIntegrator;
import pe.edu.utp.poo.adaptive.core.config.ConfigLoader;
import pe.edu.utp.poo.adaptive.core.config.ConfigurationException;
import pe.edu.utp.poo.adaptive.core.config.RuleConfig;
import pe.edu.utp.poo.adaptive.core.engine.AdaptationEngine;
import pe.edu.utp.poo.adaptive.core.engine.ExecutionLog;
import pe.edu.utp.poo.adaptive.core.engine.LogEntry;
import pe.edu.utp.poo.adaptive.core.engine.RuleFactory;
import pe.edu.utp.poo.adaptive.core.engine.StrategyRegistry;
import pe.edu.utp.poo.adaptive.core.monitor.EnergyErrorMetric;
import pe.edu.utp.poo.adaptive.core.monitor.FpsMetric;
import pe.edu.utp.poo.adaptive.core.monitor.MetricsMonitor;
import pe.edu.utp.poo.adaptive.core.reflect.PluginLoader;
import pe.edu.utp.poo.adaptive.domain.model.Context;
import pe.edu.utp.poo.adaptive.domain.rules.AdaptationRule;
import pe.edu.utp.poo.adaptive.domain.rules.Decision;
import pe.edu.utp.poo.adaptive.domain.rules.EnergyErrorRule;
import pe.edu.utp.poo.adaptive.domain.rules.LowFpsRule;
import pe.edu.utp.poo.adaptive.domain.rules.PrecisionModeRule;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Monitor, reglas y motor de adaptacion")
class EngineTest {

    private StrategyRegistry<PhysicsIntegrator> registry;
    private List<AdaptationRule> rules;

    @BeforeEach
    void setUp() {
        registry = new PluginLoader().load(new ConfigLoader().loadDefault()).registry();
        rules = RuleFactory.fromConfig(new ConfigLoader().loadDefault().getRules());
    }

    private AdaptationEngine engine(int cooldown) {
        return new AdaptationEngine(rules, registry, "euler", cooldown);
    }

    @Test
    void fpsMetricIsAMovingAverage() {
        FpsMetric fps = new FpsMetric(2);
        assertEquals(0.0, fps.value());
        fps.recordFrame(10_000_000);          // 100 FPS
        assertEquals(100.0, fps.value(), 1e-9);
        fps.recordFrame(30_000_000);          // promedio 20 ms -> 50 FPS
        assertEquals(50.0, fps.value(), 1e-9);
        fps.recordFrame(30_000_000);          // ventana de 2: 30 ms -> 33.3 FPS
        assertEquals(1000.0 / 30, fps.value(), 1e-9);
        assertEquals(2, fps.samples());
        assertThrows(IllegalArgumentException.class, () -> fps.recordFrame(0));
        fps.reset();
        assertEquals(0, fps.samples());
    }

    @Test
    void energyMetricIsRelative() {
        EnergyErrorMetric metric = new EnergyErrorMetric();
        assertEquals(0.0, metric.value());
        metric.setReference(2.0);
        metric.record(2.1);
        assertEquals(0.05, metric.value(), 1e-12);
        assertTrue(metric.display().contains("Error de energia"));
        assertThrows(IllegalArgumentException.class, () -> metric.setReference(0));
    }

    @Test
    void monitorBuildsContextAndMap() {
        MetricsMonitor monitor = new MetricsMonitor(5);
        monitor.recordFrame(20_000_000);
        monitor.setReferenceEnergy(10);
        monitor.recordEnergy(11);
        Context c = monitor.snapshot(7, true);
        assertEquals(50.0, c.fps(), 1e-9);
        assertEquals(0.1, c.energyError(), 1e-12);
        assertTrue(c.precisionMode());
        Map<String, Double> map = monitor.asMap();
        assertEquals(List.of("FPS", "Error de energia"), List.copyOf(map.keySet()));
        assertEquals(2, monitor.metrics().size());
    }

    @Test
    void ruleFactoryBuildsSortedEnabledRules() {
        assertEquals(List.of(PrecisionModeRule.NAME, LowFpsRule.NAME, EnergyErrorRule.NAME),
                rules.stream().map(AdaptationRule::name).toList());
        RuleConfig disabled = new RuleConfig(LowFpsRule.NAME, 1, "euler", 30.0);
        disabled.setEnabled(false);
        assertTrue(RuleFactory.fromConfig(List.of(disabled)).isEmpty());
        assertThrows(ConfigurationException.class,
                () -> RuleFactory.fromConfig(List.of(new RuleConfig("inventada", 1, "euler", null))));
        assertThrows(ConfigurationException.class,
                () -> RuleFactory.fromConfig(List.of(new RuleConfig(EnergyErrorRule.NAME, 1, "verlet", 7.0))));
    }

    @Test
    void priorityDecidesWhenSeveralRulesApply() {
        AdaptationEngine engine = engine(0);
        // FPS bajos y error alto a la vez: gana fps-bajos (prioridad 20 > 10)
        Decision d = engine.decide(new Context(0, 20, 0.2, false), "verlet");
        assertEquals("euler", d.strategyId());
        assertEquals(LowFpsRule.NAME, d.ruleName());
        // Con modo precision gana RK4 (prioridad 30)
        assertEquals("rk4", engine.decide(new Context(1, 20, 0.2, true), "euler").strategyId());
    }

    @Test
    void keepsCurrentWhenNoRuleApplies() {
        Decision d = engine(0).decide(new Context(0, 60, 0.01, false), "verlet");
        assertEquals("verlet", d.strategyId());
        assertEquals(AdaptationEngine.KEEP, d.ruleName());
        Decision first = engine(0).decide(new Context(0, 60, 0.01, false), null);
        assertEquals(AdaptationEngine.DEFAULT, first.ruleName());
    }

    @Test
    void cooldownPreventsFlapping() {
        AdaptationEngine engine = engine(30);
        assertEquals("verlet", engine.decide(new Context(10, 60, 0.08, false), "euler").strategyId());
        Decision blocked = engine.decide(new Context(20, 20, 0.08, false), "verlet");
        assertEquals("verlet", blocked.strategyId());
        assertEquals(AdaptationEngine.COOLDOWN, blocked.ruleName());
        assertEquals("euler", engine.decide(new Context(40, 20, 0.08, false), "verlet").strategyId());
        engine.reset();
        assertEquals(30, engine.getCooldownSteps());
    }

    @Test
    void unsupportedStrategyIsSkipped() {
        // Regla que recomienda rk4 sin modo precision y con FPS bajos: RK4.supports() = false
        List<AdaptationRule> onlyRk4 = RuleFactory.fromConfig(List.of(new RuleConfig(LowFpsRule.NAME, 5, "rk4", 30.0)));
        AdaptationEngine engine = new AdaptationEngine(onlyRk4, registry, "euler", 0);
        assertEquals("euler", engine.decide(new Context(0, 10, 0, false), "euler").strategyId());
        assertThrows(IllegalArgumentException.class, () -> new AdaptationEngine(rules, registry, "nada", 0));
        assertThrows(IllegalArgumentException.class, () -> new AdaptationEngine(rules, registry, "euler", -1));
    }

    @Test
    void registryRejectsDuplicates() {
        PhysicsIntegrator euler = registry.require("euler");
        StrategyRegistry<PhysicsIntegrator> other = new StrategyRegistry<>();
        other.register(euler);
        assertThrows(IllegalArgumentException.class, () -> other.register(euler));
        assertThrows(IllegalArgumentException.class, () -> other.require("x"));
        assertEquals(1, other.size());
        assertEquals(2, registry.supporting(new Context(0, 10, 0, false)).size(), "rk4 no soporta 10 FPS");
    }

    @Test
    void executionLogComputesStatsWithStreams() {
        ExecutionLog log = new ExecutionLog(3);
        log.add(new LogEntry(1, "euler", "r", "m", 60, 0, 100));
        log.add(new LogEntry(2, "euler", "r", "m", 60, 0, 300));
        log.add(new LogEntry(3, "rk4", "r", "m", 60, 0, 1000));
        log.add(new LogEntry(4, "rk4", "r", "m", 60, 0, 2000));
        assertEquals(3, log.size());
        assertEquals(Map.of("euler", 2L, "rk4", 2L), log.usageByStrategy());
        assertEquals(1500.0, log.averageNanosByStrategy().get("rk4"));
        assertEquals(4, log.latest(1).get(0).step());
        assertEquals(2, log.filter(e -> e.strategyId().equals("rk4")).size());
        log.clear();
        assertEquals(0, log.entries().size());
    }
}
