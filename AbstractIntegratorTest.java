package pe.edu.utp.poo.adaptive.api;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import pe.edu.utp.poo.adaptive.domain.model.Context;
import pe.edu.utp.poo.adaptive.domain.model.PhysicsInput;
import pe.edu.utp.poo.adaptive.domain.model.PhysicsState;
import pe.edu.utp.poo.adaptive.domain.model.Vector2D;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Contrato y clase abstracta del plugin")
class AbstractIntegratorTest {

    @StrategyInfo(name = "Quieto", language = "Java")
    static class StillIntegrator extends AbstractIntegrator {
        StillIntegrator() {
            super("still");
        }

        @Override
        public PhysicsState nextState(PhysicsState current, PhysicsInput input) {
            return advance(current, input, current.position(), current.velocity());
        }
    }

    static class BrokenIntegrator extends AbstractIntegrator {
        private final boolean returnNull;

        BrokenIntegrator(boolean returnNull) {
            super("broken");
            this.returnNull = returnNull;
        }

        @Override
        public PhysicsState nextState(PhysicsState current, PhysicsInput input) {
            if (returnNull) {
                return null;
            }
            throw new IllegalStateException("boom");
        }
    }

    private final StepRequest request = new StepRequest(
            PhysicsState.initial(new Vector2D(1, 0), Vector2D.ZERO), PhysicsInput.spring(1, 1, 0.1));

    @Test
    void templateMethodWrapsSuccess() {
        StillIntegrator integrator = new StillIntegrator();
        Result<PhysicsState> result = integrator.execute(request);
        assertTrue(result.success());
        assertEquals("still", result.strategyId());
        assertEquals(0.1, result.value().time(), 1e-12);
        assertEquals(1, integrator.getExecutions());
        assertTrue(integrator.getAverageNanos() >= 0);
        assertTrue(integrator.supports(new Context(0, 1, 0, false)));
        assertEquals("Quieto (Java)", integrator.toString());
    }

    @Test
    void exceptionsBecomeFailedResults() {
        Result<PhysicsState> result = new BrokenIntegrator(false).execute(request);
        assertFalse(result.success());
        assertNull(result.value());
        assertTrue(result.message().contains("boom"));
        assertTrue(result.asOptional().isEmpty());

        Result<PhysicsState> nullResult = new BrokenIntegrator(true).execute(request);
        assertFalse(nullResult.success());
        assertEquals("broken", new BrokenIntegrator(true).toString());
    }

    @Test
    void resultIsAGenericFunctor() {
        Result<Integer> ok = Result.ok(21, "x", 5);
        Result<String> mapped = ok.map(v -> "v=" + (v * 2));
        assertEquals("v=42", mapped.value());
        assertEquals(5, mapped.elapsedNanos());
        Result<String> failed = Result.<Integer>failure("x", 1, "mal").map(String::valueOf);
        assertFalse(failed.success());
        assertEquals("mal", failed.message());
        assertThrows(IllegalArgumentException.class, () -> new Result<>(1, "x", -1, true, null));
    }

    @Test
    void integratorNeedsAnId() {
        assertThrows(IllegalArgumentException.class, () -> new AbstractIntegrator(" ") {
            @Override
            public PhysicsState nextState(PhysicsState current, PhysicsInput input) {
                return current;
            }
        });
        assertThrows(NullPointerException.class, () -> new StepRequest(null, request.input()));
    }
}
