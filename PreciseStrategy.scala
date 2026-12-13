package pe.edu.utp.poo.adaptive.plugins.scalaimpl

import pe.edu.utp.poo.adaptive.api.{AbstractIntegrator, StrategyInfo}
import pe.edu.utp.poo.adaptive.domain.model.{Context, PhysicsInput, PhysicsState, Vector2D}

/**
 * @brief Plugin Scala C: integrador Runge-Kutta de 4to orden (maxima precision).
 *
 * Escrito en Scala 3 pero hereda de la clase abstracta Java AbstractIntegrator,
 * por lo tanto cumple el mismo contrato PhysicsIntegrator. El nucleo Java lo
 * descubre y lo crea con Reflection igual que a los plugins Java.
 *
 * Estilo funcional: cada etapa k es un valor inmutable (Derivative) y el paso final
 * es una combinacion ponderada.
 */
@StrategyInfo(
  name = "Runge-Kutta 4",
  language = "Scala",
  description = "Cuatro evaluaciones de fuerza por paso. Error local O(dt^5): maxima precision.",
  cost = 4
)
class PreciseStrategy extends AbstractIntegrator(PreciseStrategy.Id):

  /** RK4 es caro: solo se recomienda en modo precision o si hay FPS de sobra. */
  override def supports(c: Context): Boolean =
    c.precisionMode() || c.fps() >= PreciseStrategy.MinFps

  override def nextState(current: PhysicsState, input: PhysicsInput): PhysicsState =
    import PreciseStrategy.*
    val dt = input.dt()
    val x0 = current.position()
    val v0 = current.velocity()

    // f(x, v) = (dx/dt, dv/dt) = (v, a(x))
    val derive: (Vector2D, Vector2D) => Derivative =
      (x, v) => Derivative(v, input.acceleration(x))

    val k1 = derive(x0, v0)
    val k2 = derive(x0 + k1.dx * (dt / 2), v0 + k1.dv * (dt / 2))
    val k3 = derive(x0 + k2.dx * (dt / 2), v0 + k2.dv * (dt / 2))
    val k4 = derive(x0 + k3.dx * dt, v0 + k3.dv * dt)

    val stages = List(k1 -> 1.0, k2 -> 2.0, k3 -> 2.0, k4 -> 1.0)
    val dx = stages.map((k, w) => k.dx * w).reduce(_ + _) * (dt / 6)
    val dv = stages.map((k, w) => k.dv * w).reduce(_ + _) * (dt / 6)

    new PhysicsState(x0 + dx, v0 + dv, current.time() + dt)

/** Companion object: constantes y utilidades del plugin. */
object PreciseStrategy:
  /** Identificador usado en reglas y configuracion. */
  val Id: String = "rk4"

  /** FPS minimos para usar RK4 fuera del modo precision. */
  val MinFps: Double = 30.0

  /** Derivada de una etapa RK4 (case class inmutable). */
  final case class Derivative(dx: Vector2D, dv: Vector2D)

  /** Operadores sobre el record Java Vector2D (extension methods de Scala 3). */
  extension (a: Vector2D)
    def +(b: Vector2D): Vector2D = a.plus(b)
    def *(k: Double): Vector2D = a.times(k)
