package pe.edu.utp.poo.adaptive.plugins.fixtures;

import pe.edu.utp.poo.adaptive.api.AbstractIntegrator;
import pe.edu.utp.poo.adaptive.api.StrategyInfo;

/** Invalida: es abstracta. */
@StrategyInfo(name = "Abstracta", language = "Java")
public abstract class AbstractFixture extends AbstractIntegrator {

    protected AbstractFixture() {
        super("abstracta");
    }
}
