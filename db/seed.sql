-- =====================================================================
-- Datos de prueba. Ejecutar DESPUES de schema.sql.
-- (La aplicacion tambien crea estos escenarios sola si la tabla esta vacia.)
-- =====================================================================

INSERT INTO scenario (name, description, mass, stiffness, dt, steps, render_cost_ms, precision_mode, initial_strategy)
VALUES
 ('Normal',           '60 FPS y error bajo: se mantiene Euler.',                         1.0, 4.0, 0.01, 100, 16.6, FALSE, 'euler'),
 ('FPS bajos',        'Render pesado (45 ms/cuadro = 22 FPS): Verlet cambia a Euler.',    1.0, 4.0, 0.01, 300, 45.0, FALSE, 'verlet'),
 ('Error de energia', '60 FPS; Euler acumula error > 5 % y cambia a Verlet.',             1.0, 4.0, 0.01, 600, 16.6, FALSE, 'euler'),
 ('Modo precision',   'El usuario pide precision (35 FPS): se carga RK4 escrito en Scala.', 1.0, 4.0, 0.01, 600, 28.0, TRUE, 'euler'),
 ('Paso grande',      'dt = 0.05: el error crece rapido, prueba de estabilidad.',          1.0, 4.0, 0.05, 400, 16.0, FALSE, 'euler');

-- Una ejecucion de ejemplo con su evento de adaptacion
INSERT INTO simulation_run (scenario_id, scenario_name, initial_strategy, final_strategy, steps, avg_fps,
                            max_energy_error, final_energy_error, switches, duration_ms)
SELECT id, name, 'euler', 'verlet', 600, 60.24, 0.0503, 0.0501, 1, 12
FROM scenario WHERE name = 'Error de energia';

INSERT INTO adaptation_event (run_id, step, from_strategy, to_strategy, rule_name, reason, fps, energy_error)
SELECT MAX(id), 122, 'euler', 'verlet', 'error-energia',
       'Error de energia 5.002 % > 5.0 %: se busca estabilidad', 60.24, 0.0500
FROM simulation_run;

-- Consultas utiles para la defensa
-- SELECT * FROM scenario;
-- SELECT r.id, r.scenario_name, r.initial_strategy, r.final_strategy, r.switches FROM simulation_run r;
-- SELECT e.step, e.from_strategy, e.to_strategy, e.rule_name, e.reason FROM adaptation_event e WHERE e.run_id = 1;
