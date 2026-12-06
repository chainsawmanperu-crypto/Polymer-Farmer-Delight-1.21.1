# Farmer's Delight Polymer Patch — backport a Minecraft 1.21.1 (Fabric)

Hace que **Farmer's Delight Refabricated 1.21.1-3.4.0** funcione **100 % del lado del servidor**:
los jugadores entran con un cliente **vanilla** (sin mods) y ven los bloques, ítems, GUI, partículas y
sonidos de Farmer's Delight gracias a [Polymer](https://github.com/Patbox/polymer) 0.9.19+1.21.1 y a un
resource pack generado automáticamente.

Es un backport de [PolymerPorts/farmers-delight-patch](https://github.com/PolymerPorts/farmers-delight-patch)
(Patbox, LGPL-3.0). Ver [NOTICE](NOTICE) y [Licencias](#licencias).

> **Estado:** el código fue escrito y revisado contra las fuentes reales de Polymer, FactoryTools, sgui,
> Farmer's Delight y los mappings Yarn 1.21.1, pero **todavía no fue compilado ni probado en un servidor**
> (el entorno donde se escribió no tiene acceso a los repositorios de Mojang/Fabric). La primera compilación
> real la haces tú: ver [Compilar](#compilar) y [Checklist de pruebas](#checklist-de-pruebas-en-servidor-dedicado).

---

## Requisitos

| Componente | Versión |
|---|---|
| Minecraft | 1.21.1 |
| Java | 21 |
| Fabric Loader | ≥ 0.19 |
| Fabric API | 0.116.11+1.21.1 (o compatible) |
| Polymer (`polymer-bundled`: ya trae core, blocks, resource-pack, autohost, virtual-entity y reg-sync-manipulator) | 0.9.19+1.21.1 |
| Farmer's Delight Refabricated | 1.21.1-3.4.0 |
| FactoryTools, sgui | incluidos dentro del jar (jar-in-jar) |

`polymer-autohost` ya viene dentro de `polymer-bundled`: sirve el resource pack automáticamente **por el mismo puerto del
servidor** (proveedor `polymer:automatic`; la dirección se puede forzar con `forced_address` en `config/polymer/auto-host.json`).
El zip generado queda en `polymer/resource_pack.zip` (se regenera con `/polymer generate-pack`).

## Compilar

```bash
./gradlew build
```

El jar para el servidor queda en `build/libs/farmers-delight-polymer-patch-<versión>.jar` (el `-sources.jar` es solo para desarrollo).

**Farmer's Delight como dependencia.** `build.gradle` lo busca en este orden:

1. `libs/FarmersDelight-1.21.1-3.4.0.jar` (si pones el jar ahí; ver `libs/README.md`).
2. Maven de Modrinth: `maven.modrinth:farmers-delight-refabricated:<farmersdelight_version>`.
3. `mavenLocal()`.

Si Gradle no resuelve la versión de Modrinth, descarga el jar de FD desde Modrinth, ponlo en `libs/` con
**exactamente** ese nombre (o cambia `farmersdelight_version` en `gradle.properties`) y vuelve a compilar.
El jar de FD **nunca** se incluye dentro de este mod.

## Sin compilar en tu PC (GitHub + Kaggle)

Si no tienes acceso a la carpeta del servidor (p. ej. corre en un notebook de Kaggle) ni quieres instalar Java/Gradle:

1. Crea un repositorio **público** en GitHub y sube todo el contenido de esta carpeta (incluida `.github/workflows/build.yml`).
   Si el navegador no sube la carpeta oculta `.github`, crea el archivo desde la web: *Add file → Create new file*, nombre
   `.github/workflows/build.yml`, y pega el contenido.
2. En la pestaña **Actions** se ejecuta *Compilar* (tarda unos minutos). Si falla, copia el error y mándalo.
3. Al terminar queda un jar con link fijo:
   `https://github.com/<usuario>/<repo>/releases/download/latest/farmers-delight-polymer-patch.jar`
4. En el notebook de Kaggle (`TIPO_SERVIDOR = "fabric"`, `VERSION_MC = "1.21.1"`):

```python
MODS = ["fabric-api", "polymer", "farmers-delight-refabricated",
        "https://github.com/<usuario>/<repo>/releases/download/latest/farmers-delight-polymer-patch.jar"]
```

El resource pack **no** hay que subirlo a ningún lado: el servidor lo genera al arrancar y se lo manda a cada jugador al
entrar (autohost, mismo puerto). Los jugadores no necesitan instalar nada.
Ojo: el notebook también genera un `.mrpack`/zip "para jugadores" con esos mods; con este parche **no** hace falta usarlo.

## Instalar en el servidor

Carpeta `mods/` del servidor:

```
fabric-api-*.jar
polymer-bundled-0.9.19+1.21.1.jar
FarmersDelight-1.21.1-3.4.0.jar
farmers-delight-polymer-patch-3.4.0.0+1.21.1.jar
```

Al arrancar, Polymer genera el resource pack (esto descarga el jar del cliente vanilla la primera vez, así que
el servidor necesita salida a internet en ese momento). Con `polymer-autohost` activo y
`require_resource_pack` el cliente lo descarga solo.

---

## Cómo funciona (arquitectura)

Polymer 0.9.19 es la versión de 1.21.1: **no** tiene la API de *overlays* que usa el parche original (esa API
apareció en versiones muy posteriores), ni `polymer-resource-pack-extras`, ni `item_model`. Como no se puede
"inventar" una API que no existe, este proyecto construye su propia capa equivalente usando solo lo que 0.9.19
ofrece de verdad (`PolymerBlock`, `PolymerItem`, `PolymerEntity`, `PolymerStatusEffect`, virtual-entity, etc.):

```
FD llama RegUtils.register(...)
        │   mixin.mod.RegUtilsMixin  (único punto de enganche de registro)
        ▼
Overlays.registerBlock / registerItem  ──►  mapa  Block/Item → estrategia (FactoryBlock / ItemOverlay)
PolymerEntityUtils / PolymerComponent / PolymerSoundEvent / PolymerItemGroupUtils ...
```

* **`OverlayBlock / OverlayItem / OverlayEntity / OverlayEffect`** son interfaces con métodos `default` que
  extienden las interfaces de Polymer y delegan en `Overlays`. Los mixins `BlockOverlayMixin`, `ItemOverlayMixin`,
  `EntityOverlayMixin`, `EffectOverlayMixin`… las añaden con `implements` a las clases de FD (así Polymer, que
  funciona por `instanceof`, las ve como bloques/ítems Polymer).
* **Clases vanilla instanciadas por FD** (`new Block`, `new SlabBlock`, `new Item`, `new BlockItem`,
  `new SignItem`, `new HangingSignItem`, `new ItemNameBlockItem`, `new DoubleHighBlockItem`) no se pueden mixinar
  directamente. `PatchMixinPlugin` (ASM, en tiempo de carga) reescribe esas instanciaciones en `ModBlocks` /
  `ModItems` para que usen las subclases `Plain*` de este mod, que sí implementan las interfaces overlay.
  Si el descriptor de un constructor no coincide, falla de inmediato con un mensaje claro en vez de en runtime.
* **Visuales de bloques:** los *blockstates* JSON de FD se leen con un parser propio (`BlockStateModelManager`) y
  se dibujan con `ItemDisplayElement`s (virtual-entity), apoyados en un bloque vanilla "marcador"
  (barrier, trapdoor, tripwire, sapling, vine, kelp…) para colisión/selección.
* **Ítems:** se muestran como un ítem vanilla base + `custom_model_data` (resource pack generado).
* **GUI de la olla (`CookingPotUi`):** cofre 9x3 de sgui con fuente/texturas generadas; reutiliza los `Slot` del
  `CookingPotMenu` real, así que reglas de inserción y resultado son las de FD.

### Qué hace cada mixin

| Mixin | Para qué |
|---|---|
| `RegUtilsMixin` | Hook de registro: overlays, entidades/componentes/sonidos Polymer, pestañas de creativo, partículas y menús (no registrables con cliente vanilla) |
| `BlockOverlayMixin`, `ItemOverlayMixin`, `AnonymousItemOverlayMixin`, `EntityOverlayMixin`, `EffectOverlayMixin`, `RecipeOverlayMixin` | Añaden las interfaces Polymer/overlay a las clases de FD (recetas → `PolymerRecipe`) |
| `ModBlocksMixin`, `ModItemsMixin` | Marcadores para que el plugin ASM reescriba los constructores vanilla |
| `BlockNonOpaqueMixin` | Los bloques overlay se registran no-opacos (luz correcta, sin caras ocultas) |
| `ServerPlayerEntityMixin` | Abre `CookingPotUi` en lugar del menú nativo (el cliente vanilla no conoce ese `ScreenHandlerType`) |
| `CookingPotBlockEntityMixin`, `StoveParticlesMixin`, `StoveBlockEntityMixin` | Animaciones/partículas que FD hace en el cliente se ejecutan en el servidor (`ServerParticles`) |
| `SkilletBlockEntityMixin`, `CuttingBoardBlockEntityMixin`, `StoveBlockEntityMixin` | Sincronizan el inventario con los modelos (ítems flotando en sartén/tabla/estufa) |
| `SkilletItemMixin` | Cocinar en mano: la barra de durabilidad muestra el progreso, sonido sin fuente nula |
| `SafetyNetBlockMixin` + `BounceHelper` | Rebote de la red de seguridad sin lógica en el cliente (paquete de explosión con velocidad) |
| `CollisionShapeMixin` | Olla y sartén: colisión = forma del contorno |
| `ConfigurationMixin` | La config *client* de FD existe también en servidor dedicado (Polymer genera tooltips en el servidor) |
| `BlockEntityDataMixin`, `CanvasSignBlockEntityMixin`, `HangingCanvasSignBlockEntityMixin`, `CanvasSignPlacedMixin` | Carteles de lona: el cliente recibe un `SIGN`/`HANGING_SIGN` vanilla para poder ver el texto |

### Estructura del proyecto

```
src/main/java/eu/pb4/farmersdelightpatch/
├── impl/
│   ├── FarmersDelightPolymerPatch.java   entrypoint
│   ├── overlay/   capa de overlays (interfaces + Overlays + ItemOverlay + BreakEffects)
│   ├── block/     FactoryBlocks base y subclases Plain* de bloques
│   ├── item/      PolyBaseItem, PolySkilletItem y subclases Plain* de ítems
│   ├── model/     modelos de display (tabla, sartén, estufa, carteles, blockstates genéricos)
│   ├── res/       generación del resource pack (modelos de carteles, atlas, fuente/GUI)
│   ├── ui/        CookingPotUi (sgui)
│   ├── polydex/   stub (ver limitaciones)
│   └── util/      ServerParticles, BounceHelper
└── mixin/
    ├── plugin/PatchMixinPlugin.java      reescritor ASM
    └── mod/ …                            mixins sobre FD
```

---

## Cobertura de funciones y limitaciones conocidas

| Función de FD | Estado |
|---|---|
| Todos los ítems y bloques (≈200 ítems) | Overlay con modelo propio en el resource pack |
| Cultivos (col, tomate, cebolla, arroz), plantas silvestres, rico suelo/labranza, compost | Marcador vanilla + modelo del blockstate |
| Olla de cocina (GUI, progreso, partículas, sonidos) | GUI sgui equivalente |
| Tabla de cortar (colocar/cortar/clavar herramienta, partículas) | Funcional, modelo display |
| Sartén (bloque + cocinar en mano) | Funcional, progreso en barra de durabilidad |
| Estufa (ítems, humo, llamas, crepitar) | Funcional, simulada en servidor |
| Tatami, bambú/paja, cuerdas, red de seguridad, cestas, armarios, pasteles, banquetes | Overlay; red con rebote simulado |
| Carteles de lona (todos los colores, colgantes y de pared) | Texto visible vía `SIGN`/`HANGING_SIGN` swap |
| Efectos Comfort/Nourishment, tomate podrido (entidad → bola de nieve) | Funcional |
| Recetas (olla, tabla, masa, servir) | Datapack normal; `PolymerRecipe` evita sincronizarlas al cliente |
| Sonidos, partículas custom | Sustituidos por equivalentes vanilla (partículas) / empaquetados (sonidos) |

Limitaciones (diferencias reales respecto al mod con cliente):

* **Sin predicción de colocación**: un cliente vanilla ve el bloque tras la respuesta del servidor (≈1 tick de ping).
* **Partículas custom** (`star`, etc.) se reemplazan por partículas vanilla; el *break particle* se aproxima con un
  bloque vanilla del mismo `SoundType`.
* **Animaciones de beber y sincronización de tamaño de pila** del original no se portaron.
* **Polydex**: la integración de páginas de recetas no está portada (stub en `impl/polydex`); el botón de
  recetas de la olla no aparece. Se prefirió no inventar la API de Polydex 1.2.6.
* **Rendimiento**: cada bloque con modelo usa entidades display; muchas estufas/tablas juntas cuestan tráfico.
* **Recipe book / REI / EMI** de FD no existen para clientes vanilla.

---

## Checklist de pruebas en servidor dedicado

Sin cliente (consola del servidor):

- [ ] El servidor arranca sin `MixinApplyError` ni `InvalidInjectionException`.
- [ ] En el log aparece `Rewrote N vanilla constructor calls in vectorwing.farmersdelight.common.registry.ModBlocks` (y `ModItems`) con N > 0.
- [ ] No hay warnings `has no model file` para ítems (hay uno por ítem sin modelo).
- [ ] Polymer genera `polymer/resource_pack.zip` y no lista errores de modelos/texturas faltantes.

Con un cliente **vanilla 1.21.1** (sin ningún mod, resource pack del servidor aceptado):

- [ ] Se puede entrar y no hay desconexión por registros (`reg-sync-manipulator` activo).
- [ ] `/give @s farmersdelight:cooking_pot` muestra el modelo correcto; colocarlo y abrirlo muestra la GUI.
- [ ] Cocinar una receta: progreso, vapor, resultado con cuenco.
- [ ] Tabla de cortar: poner pan/verdura, cortar con cuchillo, partículas y sonido.
- [ ] Sartén: colocar, poner comida sobre estufa, cocinar en mano (barra de durabilidad).
- [ ] Estufa: ítems visibles, humo, llamas.
- [ ] Cultivar col/tomate/arroz y cosechar; tatami; cuerda; red de seguridad (rebote).
- [ ] Cartel de lona: colocar, editar texto, ver el color de fondo.
- [ ] Comer un banquete / pastel; efectos Comfort/Nourishment.
- [ ] Reiniciar y comprobar que los datos de bloques/BE persisten.

Si algo falla, copia el **log completo** (`logs/latest.log`) y el primer `Caused by:`.

## Riesgos pendientes de verificar al compilar

Cosas que no pude comprobar sin compilador/runtime (y por tanto no afirmo que funcionen):

1. Que exista en Modrinth la versión `1.21.1-3.4.0` de FD (el workflow de GitHub lista las que hay si no la encuentra). El código del parche se escribió contra el código fuente de esa versión: si el servidor usa otra (p. ej. 3.3.2), algún mixin podría no aplicar.
2. Comportamiento en runtime del plugin ASM y de los descriptores de constructores generados.
3. Nombres de constantes de registro de Yarn derivadas del id (`SoundEvents.INTENTIONALLY_EMPTY`, etc.).
4. Numeración de las clases anónimas `ModItems$1` / `ModItems$2` (se asumió el orden del código fuente).
5. Qué hace el cliente vanilla con los payloads propios de FD (se asume que se ignoran).

## Mantenimiento

* Cambios de versión de dependencias: solo `gradle.properties`.
* Para nuevos ítems/bloques de FD no hace falta tocar nada si pasan por `RegUtils.register`; el overlay se
  elige en `Overlays.registerBlock` (por clase/nombre) y `registerItem`.
* Para un nuevo tipo de bloque con visual propio: crea un `FactoryBlock` en `impl/block` y/o un modelo en
  `impl/model`, y añádelo a `Overlays.registerBlock`.

## Licencias

* Este proyecto: **LGPL-3.0** (ver [LICENSE](LICENSE)), derivado de la obra de Patbox.
* Polymer, FactoryTools, sgui: LGPL-3.0 (Patbox).
* Farmer's Delight / Refabricated: **MIT** (c) 2020 vectorwing. No se redistribuye su jar; los assets se leen del mod
  instalado y se copian al resource pack generado — conserva su aviso MIT si distribuyes ese pack.

Detalle completo en [NOTICE](NOTICE).
