-- =====================================================================
-- Esquema de la base de datos del sistema adaptativo (proyecto final POO)
-- Compatible con MySQL 8.x y con H2 (MODE=MySQL), que es la base embebida
-- que se usa por defecto. La aplicacion ejecuta este archivo al arrancar,
-- por eso todas las sentencias usan IF NOT EXISTS.
-- =====================================================================

-- Escenarios de simulacion (CRUD completo desde la GUI)
CREATE TABLE IF NOT EXISTS scenario (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    name             VARCHAR(80)  NOT NULL,
    description      VARCHAR(255),
    mass             DOUBLE       NOT NULL,
    stiffness        DOUBLE       NOT NULL,
    dt               DOUBLE       NOT NULL,
    steps            INT          NOT NULL,
    render_cost_ms   DOUBLE       NOT NULL,
    precision_mode   BOOLEAN      NOT NULL DEFAULT FALSE,
    initial_strategy VARCHAR(30)  NOT NULL,
    created_at       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_scenario_name UNIQUE (name),
    CONSTRAINT ck_scenario_mass CHECK (mass > 0),
    CONSTRAINT ck_scenario_steps CHECK (steps > 0)
);

-- Ejecuciones (resumen de cada corrida)
CREATE TABLE IF NOT EXISTS simulation_run (
    id                 INT AUTO_INCREMENT PRIMARY KEY,
    scenario_id        INT,
    scenario_name      VARCHAR(80)  NOT NULL,
    initial_strategy   VARCHAR(30)  NOT NULL,
    final_strategy     VARCHAR(30)  NOT NULL,
    steps              INT          NOT NULL,
    avg_fps            DOUBLE       NOT NULL,
    max_energy_error   DOUBLE       NOT NULL,
    final_energy_error DOUBLE       NOT NULL,
    switches           INT          NOT NULL,
    duration_ms        BIGINT       NOT NULL,
    created_at         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_run_scenario FOREIGN KEY (scenario_id)
        REFERENCES scenario (id) ON DELETE SET NULL
);

-- Registro de adaptacion: que componente se uso, desde que paso y por que
CREATE TABLE IF NOT EXISTS adaptation_event (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    run_id        INT          NOT NULL,
    step          BIGINT       NOT NULL,
    from_strategy VARCHAR(30),
    to_strategy   VARCHAR(30)  NOT NULL,
    rule_name     VARCHAR(40)  NOT NULL,
    reason        VARCHAR(255) NOT NULL,
    fps           DOUBLE       NOT NULL,
    energy_error  DOUBLE       NOT NULL,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_event_run FOREIGN KEY (run_id)
        REFERENCES simulation_run (id) ON DELETE CASCADE
);
