# Changelog — Warhost

## Sin publicar

Versión de trabajo `0.0.0-beta.1`. Estado verificado el 2026-10-27: `build` y `runServer` correctos; nada probado en cliente.

- Core: registro (`DeferredRegister`), red con payloads, contenedor de la mesa de ingeniería, investigación (objetivos por defecto), toolkit de GUI sobre `GuiGraphics` (núcleo y elementos simples) y comando `/warhost_guitest`.
- Structure: modelo de plantilla, parser y cargador `.aws`, escáner y exportador, builder ticked con rotación, puertas, validador de biomas, feature de worldgen con plantilla de ejemplo y comandos `/warhost` (`hello`, `spawnnpc`, `loadtemplates`, `buildstructure`, `scan`).
- NPC: entidad de facción, renderer, huevo de aparición, facciones y órdenes por defecto (sin IA ni comercio todavía).
- Automation: worksites mínimos (cantera, granja, tala), `WorksiteManager`, buzón y chunkloader.
- Vehicle: catapulta y misil básicos.
- Assets originales de AW2 copiados (texturas, modelos, sonidos, recetas de investigación, plantillas); licencias de terceros pendientes, ver `docs/LICENCIAS.md`.
- Proyecto creado: análisis del port de Ancient Warfare 2 (1.12.2) a NeoForge 1.21.1, decisiones de alcance y licencias, plan de ruta.

## [0.0.0-beta.42] - 2027-01-01

Compilado; GameTests no repetidos y sin probar en cliente.

### Fixed

- El **volante de almacenamiento** recalcula su capacidad al poner o quitar volantes pegados a él (se comprueba cada segundo); antes solo lo hacía al colocarlo. Los ya construidos se corrigen solos y, si encogen, pierden la energía que no cabe.

## [0.0.0-beta.41] - 2027-01-01

Compilado; GameTests no repetidos y sin probar en cliente.

### Fixed

- Las **máquinas de par** transmiten a la que se coloca después sin recargar el chunk, y dejan de enviar par a una que se ha quitado. Los cruces y distribuidores actualizan sus conexiones.
- El **molino** recalcula su tamaño al ampliar o romper la cruz (se comprueba cada segundo). El tamaño es el número de aspas de la cruz: 5, 9, 13…; antes nunca pasaba de las contiguas al centro. Los molinos ya construidos se corrigen solos y los grandes producen más.
- El **objeto de puerta** muestra el icono de su tipo; antes siempre el de la puerta básica de hierro.

## [0.0.0-beta.40] - 2026-12-31

Octava y última pieza de la renovación de los assets heredados de Ancient Warfare 2: armas de asta, mesas, ayuntamiento e interfaz, igual en NeoForge, Forge y Fabric. GameTests no repetidos; sin probar en cliente.

### Changed

- **Modelos nuevos** de las 5 alabardas, 5 lanzas, 7 picas (con las de hielo y obsidiana), el garrote gigante y el escudo de búfalo.
- **Modelos nuevos** de la mesa de ingeniería, la mesa de investigación (con y sin libro) y el ayuntamiento, que deja de tener textura animada.
- **Interfaz de tablero de roble**: ventanas, botones, casillas, pestañas, barras, huecos y libro del manual.
- El texto de los botones al pasar el ratón es amarillo claro y el de la capacidad del almacén, blanco, para que se lean sobre la madera.

### Fixed

- Los botones, pestañas y ventanas ya no aplastan su textura al encogerse: los bordes se dibujan a tamaño real.
- El JAR incluye `LICENSE` y `NOTICE`, como en Forge y Fabric.

## [0.0.0-beta.39] - 2026-12-31

Séptima pieza de la renovación de los assets heredados de Ancient Warfare 2: el módulo de estructuras, los iconos y los NPC, igual en NeoForge, Forge y Fabric. GameTests no repetidos; sin probar en cliente.

### Changed

- **67 modelos de bloque nuevos** con estilo de campamento de asedio: altares, braseros, tronos y asientos, monedas, cestos, urna, mesa de planos, estaca, poste, horca, jaula, potro, tótems, ídolos y generador avanzado. Colisiones y botín sin cambios.
- **44 estandartes de facción** repintados con un emblema propio; 16 facciones no tenían dibujo y salían en rosa.
- Texturas nuevas de altares, ceniza, constructor y escáner; iconos nuevos de puertas, ataúdes, estaca, poste, horca, jaula y potro.

- **173 iconos** de inventario repintados a mano a 32×32: componentes, herramientas, órdenes, bastones, instrumentos, munición, blindajes, materiales y mejoras.
- **15 escudos, 5 cuchillas y 2 guadañas** con modelo nuevo, con volumen y dibujo por ambas caras.
- **14 señales de tarea** de los NPC y su aspecto por defecto.

### Fixed

- Los **ataúdes y sarcófagos** se ven: antes eran invisibles. La tapa se desliza al abrirlos y, al terminar, sueltan su botín; antes la apertura no llegaba a completarse.
- Las **puertas** se dibujan con volumen y se mueven al abrir y cerrar (suben, se deslizan o giran si son un puente); antes eran un plano fijo.
- Las **ocho lápidas** se distinguen; antes todas mostraban la primera. Las ya colocadas se corrigen al cargar.

## [0.0.0-beta.38] - 2026-12-31

Sexta pieza de la renovación de los assets heredados de Ancient Warfare 2: las máquinas de par, igual en NeoForge, Forge y Fabric. GameTests no repetidos; sin probar en cliente.

### Changed

- Las diez máquinas de par (eje, cruce, distribuidor, control de volante, volante, manivela, motor Stirling, noria, generador de molino y aspas) se dibujan con **modelos propios con piezas que giran**; antes todas eran el mismo cubo. Iconos nuevos en el inventario.
- El cruce y el distribuidor solo muestran los brazos conectados; los ejes alineados se unen sin engranajes entre medias.
- Las aspas en cruz se dibujan como un único molino del tamaño de la cruz; las sueltas, con la lona recogida.

### Fixed

- Las máquinas de par usan la dirección en la que están colocadas; antes actuaban siempre como si mirasen al norte. **Las ya colocadas pasan a transmitir hacia donde miran.**
- El giro de ejes, noria y volante se envía al cliente: antes nada giraba.

## [0.0.0-beta.37] - 2026-12-31

Quinta pieza de la renovación de los assets heredados de Ancient Warfare 2: los bloques de automatización, igual en NeoForge, Forge y Fabric. Solo texturas; GameTests no repetidos; sin probar en cliente.

### Changed

- **86 texturas de bloque nuevas** a 32×32 por cara (antes 16×16), con marco de vigas y cantoneras de hierro: cantera, granjas, tala, almacén, mesas, buzón, obrero mecánico y cargadores de chunks.
- El frente de cada puesto de trabajo lleva ahora un estandarte con su oficio (pico, trigo, hacha, jamón, pez o manzana); antes todos eran iguales.
- Los seis mecanismos traseros animados tienen dibujo y ciclo nuevos de seis fotogramas.
- Las máquinas de par siguen siendo un cubo, ahora con la textura nueva del obrero mecánico; sus modelos quedan pendientes.

## [0.0.0-beta.36] - 2026-12-31

Cuarta pieza de la renovación de los assets heredados de Ancient Warfare 2: el resto de máquinas de asedio, igual en NeoForge, Forge y Fabric. Sin cambios de jugabilidad; GameTests no repetidos; sin probar en cliente.

### Changed

- **Catapultas** (fija, móvil, sus dos versiones con torreta y la de barco): onagro con haz de cuerdas, tope acolchado y cuchara de cuero.
- **Trebuchets** (fijo, con torreta, móvil y gigante): caballete atado con cuerda y contrapeso en un cajón de piedras.
- **Cañones** (fijo, con torreta y móvil): tubo de hierro con refuerzos sobre cureña de tablas.
- **Ariete** con tejado de tablas y pieles, **carro cofre** con cofres atados, **hwacha** con tubos de caña y **barco de carga** con el casco del drakkar.
- **Proyectiles**: bola de piedra, virote y flecha con modelo y textura nuevos.
- Texturas nuevas para los cinco niveles de cada máquina (512×512) y 80 iconos nuevos. Animaciones, puntos de giro, disparo y colisión no cambian. Sin probar en cliente.

## [0.0.0-beta.35] - 2026-12-30

Tercera pieza de la renovación de los assets heredados de Ancient Warfare 2, igual en NeoForge, Forge y Fabric. Sin cambios de jugabilidad; GameTests no repetidos; sin probar en cliente.

### Changed

- **Balista de barco**: modelo rehecho (183 piezas, casco de drakkar con tablas solapadas, roda con mascarón de hierro y escudos, y la misma arma que las otras balistas), texturas nuevas para los cinco niveles (512×512) y 5 iconos nuevos. Animaciones, disparo y colisión no cambian. Sin probar en cliente.
- El arma de la balista de barco se dibujaba dos veces por fotograma; ahora, una.

## [0.0.0-beta.34] - 2026-12-30

Corrige la generación de mundo con el JAR instalado (reporte de Nickplant). GameTests 73/73; servidor dedicado con el JAR: 834 plantillas activas, estructuras y pueblos generados; sin probar en cliente.

### Fixed

- **No se generaba ninguna estructura ni pueblo con el JAR instalado**: las plantillas solo se buscaban en rutas `file:` y `jar:`, y NeoForge usa `union:`. Ahora se listan con la API de archivos de mods. En desarrollo no se veía.
- **Terreno para pueblos y estructuras**: vuelven a ignorarse todas las plantas (flores, setas, cultivos, cañas, bambú) y a aceptarse minerales, piedra, roca, terracota y caminos, como en 1.12 (también los de otros mods, por etiquetas). Antes una sola flor invalidaba el chunk entero y casi nunca salía un pueblo. Los bloques de aldea siguen descartando el terreno a propósito.
- Si no se carga ninguna plantilla, el registro lo muestra como error.

## [0.0.0-beta.33] - 2026-12-29

Segunda pieza de la renovación de los assets heredados de Ancient Warfare 2, igual en NeoForge, Forge y Fabric. Sin cambios de jugabilidad; GameTests no repetidos; sin probar en cliente.

### Changed

- **Balista móvil y balista móvil con torreta**: modelo rehecho (124 piezas, con la misma arma que la balista fija y ruedas con llanta de hierro), texturas nuevas para los cinco niveles (512×512) y 10 iconos nuevos. Animaciones, disparo y colisión no cambian. Sin probar en cliente.

## [0.0.0-beta.32] - 2026-12-28

Los mods hermanos dejan de ser obligatorios. GameTests 73/73 con los mods hermanos y 73/73 sin ellos (11 se saltan por necesitarlos); sin probar en cliente.

### Changed

- **Rustic Hearth, Enchanter's Bench, Steeped, Primitive Menagerie y Soulbound Summoner pasan a opcionales** (`type="optional"`; `optionalDependency` en CurseForge), igual que en Forge y Fabric. Sin ellos, sus bloques en las plantillas quedan en aire, los spawners hostiles generan zombis y los pacíficos quedan inactivos.
- Entorno de desarrollo: `-PwithoutSiblings` arranca sin los mods hermanos; las GameTests que los necesitan se saltan si faltan (`SiblingMods`).

## [0.0.0-beta.31] - 2026-12-27

Primera pieza de la renovación de los assets heredados de Ancient Warfare 2. GameTests 73/73; sin probar en cliente.

### Changed

- **Balista fija y balista fija con torreta**: modelo rehecho (58 piezas, misma silueta con refuerzos y brazos curvos), texturas nuevas para los cinco niveles (512×512) y 10 iconos nuevos. Animaciones, disparo y colisión no cambian. Sin probar en cliente.

## [0.0.0-beta.30] - 2026-12-25

Arreglos de las mesas de fabricación, encontrados al portar a Fabric. GameTests 73/73 (6 nuevas, que fallaban antes del cambio); sin probar en cliente.

### Fixed

- **Fabricación gratis**: las mesas de ingeniería, automática y de almacén entregaban el resultado sin gastar los ingredientes cuando faltaban en su almacén. Ahora la de ingeniería y la de almacén gastan la rejilla, y la automática no fabrica. El Mayús+clic en la mesa del almacén también cobra.
- **Copia de órdenes**: la receta funciona en la mesa de trabajo y en la mesa de ingeniería.
- **Manual del primer crafteo**: se entrega al fabricar en la mesa de ingeniería.
- **Banderas de protección sin dueño**: se pueden reclamar; añadido el mensaje de estructura conquistada.

### Notes

- En la mesa de ingeniería, tras fabricar un stack con Mayús+clic hay que cerrarla y abrirla para volver a usarlo; con el inventario casi lleno, lo que no cabe se pierde.

## [0.0.0-beta.29] - 2026-12-17

Fase A9 (Epic Fight, animaciones de combate y arreglos de NPC). GameTests 67/67; probado en cliente (Epic Fight).

### Added

- **Animaciones de ataque cuerpo a cuerpo de Epic Fight**: los NPC con la IA de melee larga (soldados de facción) reproducen la animación de ataque de su arma y el golpe se aplica en la fase de impacto. Sin Epic Fight, golpe directo como siempre.
- **Animación de disparo de Epic Fight en arqueros**: los NPC arqueros reproducen la animación de disparo al lanzar la flecha.

### Fixed

- **Nombres de NPC sin facción**: usan claves genéricas (`faction.*`) en lugar de una facción inexistente.
- **Caballería y arqueros montados**: el caballo ya no desaparece si el NBT no trae `horseLives`.
- **NPC montados**: desplazamiento de montura (`-0.7`) para que se sienten sobre la silla.

### Notes

- El NPC `npc_faction_trader` desaparece al invocarlo con `/summon` (por diseño; usar el huevo de aparición o la estructura).

## [0.0.0-beta.28] - 2026-12-16

Fase A9 (Epic Fight, ampliación). GameTests 67/67; probado en cliente (Epic Fight).

### Added

- **Epic Fight en todos los NPC**: además de los 15 de facción, ahora también usan el modelo y las animaciones de Epic Fight el NPC de facción genérico, combat, worker, courier, trader, priest, bard y siege engineer (23 tipos en total). La IA de Warhost no cambia; sin Epic Fight todo igual que antes.

## [0.0.0-beta.27] - 2026-12-14

Fase A7 (lagunas del conversor, cierre). GameTests 64/64; sin probar en cliente.

### Fixed

- **Urnas y ataúdes de las plantillas**: los ids de loot table de 1.12 (`ancientwarfare:chests/...`) ahora se convierten a su equivalente actual; antes no soltaban nada.
- **Poción de curación del sacerdote**: ya no afecta a aliados ni al propio lanzador (filtro de fuego amigo en la salpicadura).

### Added

- **Cofre de botín avanzado**: ahora tiene orientación (`facing`), conservada desde las plantillas y compatible con rotación/espejo de estructuras.

## [0.0.0-beta.26] - 2026-12-12

Fase A9 (compat opcional con Epic Fight). GameTests 60/60; sin probar en cliente.

### Added

- **Compatibilidad opcional con Epic Fight** (21.17.3.1): los 15 tipos de NPC de facción usan el modelo y las animaciones de Epic Fight. La IA de combate de Warhost no cambia. Sin Epic Fight el mod se comporta igual que antes (Epic Fight figura como dependencia opcional).

## [0.0.0-beta.25] - 2026-12-08

Fase A7 (lagunas del conversor). GameTests 60/60; sin probar en cliente.

### Fixed

- **Cuadros de las plantillas**: los datos de entidades `minecraft:*` pasan por el DataFixer de vanilla (desde 1.12), de modo que `Motive` se convierte en `variant` (p. ej. `Kebab` → `minecraft:kebab`). Las entidades de Warhost no pasan por el fixer.
- **`Damage` de 1.12 en objetos de AW**: el spawner de vehículos conserva su tipo de vehículo (`spawnData.vehType`) y la mochila su tamaño (`backpackSize`, de 0 a 3), que antes se perdían al eliminar el DataFixer el `Damage`.

### Added

- `ancientwarfarenpc:aw_npc_worker` se resuelve como NPC trabajador (`worker`) en spawners de plantillas.
- 3 GameTests nuevos (`ConverterPhaseA7GameTest`).

## [0.0.0-beta.24] - 2026-12-01

Fase A7 (lagunas del conversor). Probada en cliente por el usuario.

### Fixed

- **Los spawners vanilla de las plantillas ya generan su criatura**: `TemplateTileData` ignoraba el `teData` de `minecraft:spawner` y todos salían vacíos (unos 90 en 15 plantillas activas). `TemplateSpawnerData` lee `SpawnData.id` 1.12 (o la primera entrada de `SpawnPotentials`), lo resuelve con `LegacySpawnerEntityIds` y aplica también los tiempos y radios. Los NPC, ids retirados o desconocidos dejan el spawner vacío. 3 GameTests nuevos.
- GameTests `placesGatesWithTurns0/1` y `placesVehicleWithTurns0/1` estabilizados (lote propio, espera tick a tick y descarte de entidades).

### Added

- **Sustitutos vanilla** para los últimos bloques de mods que caían a aire en plantillas que se generan en el mundo: `dread_spawner` → spawner (conserva su criatura), `pixie_house` → bloque de seta roja, `dragon_ice_spikes` → hielo compacto, `sapphire_block` → bloque de lapislázuli, `dragonscale_silver` → terracota esmaltada gris claro y `harvestcraft:windygarden` → arbusto de bayas.

### Changed

- **Criaturas fuertes**: trolls (Ice and Fire y Dungeon Mobs), ogro verde, umber hulk y mantícoras pasan de ravager a vindicator (el ravager se atascaba en pasillos y era demasiado duro). Cíclope y minotauro siguen como ravager.

## [0.0.0-beta.23] - 2026-11-26

Fase A7 (cierre del conversor) y A8 (Better Combat). Pendiente de subir a CurseForge.

### Fixed

- **Los NPCs ya no hacen caer el juego al atacar**: `NpcAIAttackMeleeLongRange.getCoolDown` leía `ATTACK_SPEED`, atributo que los mobs no tienen por defecto en 1.21 (`Can't find attribute generic.attack_speed`). `NpcBase.createAttributes` lo añade (4,0, cooldown de 5 ticks como antes). GameTest `npcsHaveAttackSpeedAttribute`.
- **Crash `duplicate element` al construir estructuras con suavizado de bordes**: `HorizontalCoords.getPerpendicular` devolvía la misma perpendicular dos veces cuando x == 0. GameTest `BorderGeometryGameTest`.

### Added

- **Comforts (opcional)**: hamacas y sacos de dormir de las plantillas se colocan por id cuando Comforts está instalado (516 reglas), con la mitad de cabeza que las plantillas no guardan; sin Comforts siguen saliendo como aire.
- **Sustitutos vanilla** para bloques de mods sin port: Ice and Fire (oro/plata, piedra del terror, madera del terror, hielo de forja, hueso de dragón, atril), Pam's HarvestCraft (cultivos, baya de dragón, brotes, colmenas) y Quark (piedras de mundo, mármol, caliza, jaspe, pizarra, basalto, arcilla, escaleras, losas y muro). Los demás ids siguen cayendo a aire; `dread_spawner` y `pixie_house` se quedan en aire por decisión.
- A8: Better Combat y Better Mob Combat Reimagined probados en cliente con los NPCs: funcionan tal cual, sin cambios de código.

### Changed

- Entorno de desarrollo: los mods opcionales de prueba (Comforts, Better Combat, Better Mob Combat Reimagined, Cloth Config, Player Animator) se cargan solo en `runClient`/`runServer` copiándolos a `run/mods` (`prepareRunMods`); `runGameTestServer` usa su propia carpeta. Primitive Menagerie de desarrollo a beta.5.

## [0.0.0-beta.22] - 2026-11-23

Fase A7 (tablas de botín). No subida a CurseForge.

### Added

- **Tablas de botín de las plantillas**: antes el 46 % de las referencias de las plantillas (2.861 de 6.198, más 455 cofres con `LootTable`) apuntaban a tablas inexistentes en 1.21 y salían vacíos. `LootTableEquivalences` (datos en `loot_table_equivalences_1_12.json`, 133 entradas) traduce el id 1.12 al colocar la plantilla, en `TemplateTileData` y en `TileAdvancedLootChest.applyTemplateData`; los contenedores ya guardados no cambian.
- 7 tablas `warhost:inject/chests/*` (las `inject` de AW2 pasadas a 1.21) y 86 tablas `warhost:chests/*` y `warhost:entities/*` de las facciones de AW2, convertidas con el generador `LootTableGenerator` (opt-in con `WARHOST_GENERATE_LOOT=1`, reutiliza `LegacyItemStacks`): 1.219 objetos, ninguno descartado.
- Sustitutos: `village_blacksmith` → `village_weaponsmith`; Ice and Fire → `buried_treasure`; Wizardry → `stronghold_library`; Advanced Fishing → `shipwreck_supply`; las 17 tablas `compat` de mods sin port → tablas de granja, artesano o curtidor.
- GameTests: los destinos existen, cada tabla generada produce objetos registrados en 200 tiradas y el recorrido de las 1.501 plantillas falla si queda alguna referencia sin tabla (111 tablas distintas, todas resueltas).

### Fixed

- **26 avisos de datos de objetos** (`Tried to load invalid item`) a 0: libros escritos sin autor (se añade uno por defecto), color `reset` en libros, capas de estandarte `iceandfire.*` (se quitan, se conservan las demás), poción de `potioncore` y modificador `generic.reachDistance` (se descartan). `LegacyItemStacks` también descarta modificadores de atributo y capas de estandarte no registrados.
- GameTest `placestraderwithturns1`: la causa era el propio test, que calculaba el área de la estructura sin rotación (plantilla 14×11×11 con giro 1). `structureArea` ahora rota las dimensiones. `TemplateRuleEntity` avisa en el log si `addFreshEntity` falla (antes ignoraba el resultado).

### Known issues

- Las variantes condicionales de `set_nbt` (nivel de poción o encantamiento) se simplifican a una sola variante por entrada; `enchant_with_levels` usa `#minecraft:on_random_loot`.
- Las tablas de los mods sin port (HarvestCraft, Rustic, etc.) se sustituyen por tablas de granja o artesano, no por su contenido original.
- GameTest `seatfollowschairlifetime` sigue intermitente.
- Sin prueba en cliente.

## [0.0.0-beta.21] - 2026-11-22

Fase A7 (arreglo suelto). No subida a CurseForge.

### Fixed

- **Encantamientos de mods en objetos de plantillas**: los encantamientos 1.12 que no son vanilla (o sin id) se quitan antes de convertir el objeto, y cualquier encantamiento sin id que quede tras el conversor oficial también. Antes el objeto perdía todos sus encantamientos; ahora conserva los vanilla. 280 encantamientos quitados en las 1.501 plantillas; ya no hay errores de encantamiento al cargar objetos.

### Known issues

- Quedan 26 avisos de datos de objetos que no se convierten (el objeto carga, pierde esa parte): 11 libros escritos sin autor, 5 libros con color `reset`, 8 estandartes con el diseño `iceandfire.dread`, 1 poción de `potioncore` y 1 atributo `generic.reachDistance`.
- GameTest `placestraderwithturns1` sigue intermitente.
- Sin prueba en cliente.

## [0.0.0-beta.20] - 2026-11-22

Fase A7, parte 4d-2 (objetos de mods sin port). No subida a CurseForge.

### Changed

- **Objetos de mods sin port → sustituto** con la tabla nueva `data/warhost/item_equivalences_1_12.json` (532 ids aprobados por el usuario: 306 sustituidos por objetos vanilla o de Warhost, el resto se quita). Se aplica solo si el mod original no está instalado. Se conservan cantidad, nombre y encantamientos; el desgaste o variante del original se descarta.
  - Ejemplos: armas por material (alabardas, lanzas y martillos de Spartan Weaponry → los de Warhost), gemas → esmeralda, plata → hierro, pieles → cuero, comida de HarvestCraft → la vanilla más parecida, polvo de fénix → polvo de piedra luminosa, mochila de Useful Backpacks → `warhost:backpack`, Dungeon Tactics según `MODS_COMPANEROS.md`. Wizardry se quita entero.
  - Prueba sobre las 1.501 plantillas: 2.704 objetos sustituidos, 2.976 quitados por la tabla (Wizardry 1.974) y solo 2 sin entrada; ningún objeto vanilla perdido.

### Known issues

- Unos 40 objetos encantados se pierden al cargar: llevan encantamientos de mods (ids numéricos no vanilla) que el conversor oficial deja sin id. Arreglo pendiente.
- GameTest `placestraderwithturns1` sigue intermitente.
- Sin prueba en cliente.

## [0.0.0-beta.19] - 2026-11-21

Fase A7, parte 4d-1 (objetos de las plantillas). No subida a CurseForge.

### Fixed

- **Objetos de las plantillas**: los objetos en formato 1.12 se convierten con el conversor oficial de Minecraft (de la versión de datos 1343 a la actual). Conservan cantidad, variante (lana, tinte, carbón vegetal…), desgaste, encantamientos, pociones, nombre y libros escritos. Se aplica en contenedores, criaturas colocadas y equipo de los generadores.
- **Contenedores**: cofres, barriles, dispensadores, soltadores, tolvas, hornos, soportes de pociones y el cofre de botín de AW2 se rellenan con su contenido de la plantilla. La tabla de botín se sigue aplicando como antes.
- **Namespaces propios y hermanos**: `ancientwarfare*` → `warhost`, `rustic` → `rustic_hearth` (con sus excepciones, p. ej. `book` → `almanac`), `simplytea` → `steeped`, `eplus` → `enchanters_bench`, `primitivemobs` → `primitive_menagerie`, `thesummoner` → `soulbound_summoner`.
  - Prueba sobre las 1.501 plantillas: 81.292 objetos convertidos, sin fallos; ningún objeto vanilla perdido. Traducidos: NPC de AW2 25.994, resto de AW2 729, Rustic Hearth 497.

### Known issues

- Unos 5.900 objetos de mods sin port se quitan (Wizardry 1.974, Ice and Fire 729, Gaia 708, HarvestCraft 532…); su tabla de sustitutos es la fase 4d-2.
- Sin equivalente: `eplus:decorative_book` y `simplytea:cup_tea_chamomile`.
- Se pierden los metadatos de objetos de AW2 (tipo de vehículo de 33 colocadores, 13 mochilas) y el contenido de botellas de fluido y elixires de Rustic.
- GameTest `placestraderwithturns1` sigue intermitente.
- Sin prueba en cliente.

## [0.0.0-beta.18] - 2026-11-21

Fase A7 (arreglo suelto). No subida a CurseForge.

### Fixed

- **Plantillas**: `minecraft:xp_orb` → `minecraft:experience_orb`; los 10 orbes de experiencia colocados en plantillas ya se crean. Es el único id vanilla de criatura de las plantillas que no existe en 1.21.

### Known issues

- GameTest `placestraderwithturns1` intermitente (2 fallos en 3 ejecuciones: el comerciante no aparece con giro 1); sin relación con este cambio, sin analizar.
- Sin prueba en cliente.

## [0.0.0-beta.17] - 2026-11-21

Fase A7, parte 4c (sustitutos vanilla). No subida a CurseForge.

### Changed

- **Criaturas de mods sin port → sustituto vanilla** con la tabla nueva `data/warhost/entity_equivalences_1_12.json` (163 ids aprobados por el usuario; p. ej. goblins y orcos → vindicador, nagas y sirenas → ahogado, bisonte → vaca, cangrejo → araña, cíclopes y trolls → ravager). Se aplica solo si el mod original no está instalado. `remove` desactiva la entrada del generador o no crea la criatura colocada. De la criatura original solo se conservan posición, orientación, nombre, equipo y persistencia.
  - Generadores (35.422 entradas): 3.132 sustituidas y 480 quitadas; a zombi solo 74 (antes 2.584).
  - Criaturas colocadas: 383 sustituidas y 197 quitadas.
- **Bloques**: 29 sustitutos nuevos en `block_equivalences_1_12.json` (antorcha de dread → antorcha de almas, puerta de barrotes → puerta de hierro, cabezas → calavera, hielo y tierra helada de Ice and Fire → hielo compacto y nieve, entre otros). Wizardry, montones de oro, hamacas y cultivos de HarvestCraft siguen en aire.

### Fixed

- Conversor de bloques: las losas de 1.12 (`half`) quedan arriba o abajo en 1.21 (`type`); las calaveras con orientación horizontal pasan a la versión de pared; la antorcha de almas distingue pared y suelo.

### Known issues

- Los orbes de experiencia colocados (`minecraft:xp_orb`, 10) se descartan: en 1.21 son `experience_orb`.
- Sin prueba en cliente.

## [0.0.0-beta.16] - 2026-11-21

Fase A7, parte 4c (plantillas de mods sin port). No subida a CurseForge.

### Changed

- **104 plantillas que dependen de mods sin port dejan de generarse en el mundo** (`worldGenEnabled=false` en su cabecera; siguen pudiéndose construir con comandos). Carpetas completas: `ModIce&FireLairs` (29), `ModGrimoireOfGaiaLairs` (26), `ModElectroblobsTowers` (25), `ModGrimoireOfGaiaGoblins` (6), `ModGrimoireOfGaiaOrcs` (3), `ModDungeonMobsLairs` (3), `ModMowziesMobsBossLairs` (3), `ModFishUndeadRising` (2) y `ModRatsLairs` (1). Sueltas: gremio de Quark, apicultor de HarvestCraft y 4 islas (2 con hamacas de Comforts, 2 de dragón de Ice and Fire).
- Plantillas activas en la generación: de 938 a 834. `ModPrimitiveMobsLairs` sigue activa (Primitive Menagerie).

### Known issues

- Unas 23 plantillas activas de otras carpetas tienen criaturas de mods sin port: salen como zombis o no salen hasta decidir sustitutos (resto de la 4c).
- Sin prueba en cliente.

## [0.0.0-beta.15] - 2026-11-21

Fase A7, parte 4b (mods hermanos portados). No subida a CurseForge.

### Changed

- **Primitive Menagerie y Soulbound Summoner pasan a dependencias obligatorias** (`neoforge.mods.toml`: `primitive_menagerie` `[0.0.0-beta.2,)`, `soulbound_summoner` `[0.0.0-beta.1,)`; `requiredDependency` en `project.env`). Ambos necesitan Mobweave Core, que no se declara en Warhost.
- Entorno de desarrollo: CurseMaven con Primitive Menagerie beta.2, Soulbound Summoner beta.1 y Mobweave Core beta.6 en `localRuntime`.

### Fixed

- **Plantillas**: `primitivemobs:*` → `primitive_menagerie:*` y `thesummoner:summoner` → `soulbound_summoner:summoner` en reglas de entidad (1.865, antes descartadas) y generadores (464 entradas, antes zombi o desactivadas).

### Known issues

- Los objetos de estos mods dentro de cofres e inventarios y las profesiones de aldeano de Primitive Mobs aún no se remapean (fase 4d).
- Sin prueba en cliente.

## [0.0.0-beta.14] - 2026-11-20

Fase A7, parte 4a (generadores de las plantillas). No subida a CurseForge.

### Fixed

- **Los generadores (spawners) de las plantillas hacían aparecer cerdos**: el registro de entidades devuelve el cerdo para cualquier id desconocido, así que ningún id de 1.12 se detectaba como inválido. Nuevo `LegacySpawnerEntityIds`:
  - NPC de AW2 (`ancientwarfarenpc:faction.*`, 27.880 entradas) → NPC de Warhost con su facción.
  - Ids vanilla renombrados: `vindication_illager` → `vindicator`, `evocation_illager` → `evoker`, `zombie_pigman` → `zombified_piglin`, `villager_golem` → `iron_golem`, `illusion_illager` → `illusioner`.
  - Ids desconocidos: regla original de AW2 (hostil → zombi, pacífico → entrada desactivada).
- La facción de los NPC de un generador no se detectaba nunca (el código usaba una clase `NpcFaction` vacía del port).
- El mismo fallo de "cerdo por defecto" en utilidades de entidades, estatuas, botín y comandos.
- Nombres en texto plano de 1.12 en los generadores convertidos al formato actual.

### Known issues

- Las criaturas de mods externos de los generadores (≈3.000 entradas hostiles) salen como zombis hasta decidir sus sustitutos (fase 4c).
- 2 entradas `ancientwarfarenpc:aw_npc_worker` salen como zombis.
- Sin prueba en cliente.

## [0.0.0-beta.13] - 2026-11-20

Fase A7, parte 3 (puertas, vehículos y NPC de las plantillas). No subida a CurseForge.

### Added

- **Reglas de entidad de las plantillas**: registro de plugins en `StructurePluginManager` y el parser deja de descartar `awGate` (266 reglas), `AWVehicle` (438) y `AWNpc` (219).
- **Puertas** (`awGate`): se construyen con `Gate.constructGate` respetando la rotación de la estructura y el dueño (facción o jugador).
- **Vehículos** (`AWVehicle`): los 12 tipos que usan las plantillas se crean con su material, munición, mejoras y giro de torreta.
- **NPC** (`AWNpc`): `ancientwarfarenpc:faction.*` → NPC de Warhost con su facción (`factionName`) y zona de casa en su posición.
- Orden de colocación: puertas, luego vehículos y NPC, luego el resto de entidades.

### Fixed

- **Posición de todas las entidades de las plantillas** (6.124 reglas `entity` más las nuevas): la `position` se guarda con el formato de `BlockPos` de 1.12 y se leía con el de 1.21, así que salían desplazadas.
- Datos 1.12 de las entidades: se descartan `Pos`, `Motion`, UUID, dimensión, `ForgeCaps`, `ForgeData`, posiciones de cama y atributos que ya no existen; `CustomName` en texto plano pasa a componente.

### Known issues

- `gate_proxy` sigue convirtiéndose en aire: 295 de sus 4.989 celdas quedan fuera de cualquier puerta.
- El equipo de los NPC carga sin desgaste.
- Reconstruir una estructura en el mismo sitio duplica sus entidades.
- Sin prueba en cliente.

## [0.0.0-beta.12] - 2026-11-20

Fase A7, parte 2 (mods hermanos y Waystones en el conversor). No subida a CurseForge.

### Changed

- **Rustic Hearth, Enchanter's Bench y Steeped pasan a dependencias obligatorias** (`neoforge.mods.toml`: `rustic_hearth` `[0.0.0-beta.1,)`, `enchanters_bench` `[0.0.0-beta.6,)`, `steeped` `[0.0.0-beta.6,)`; `requiredDependency` en `project.env`). Waystones sigue opcional.
- Entorno de desarrollo: CurseMaven con los jars publicados de los tres mods, Waystones 21.1.47 y Balm 21.0.67 en `localRuntime` (solo para ejecutar `runClient`, `runServer` y GameTests; no hay dependencia de código).

### Fixed

- **Plantillas**: `rustic:*` → `rustic_hearth:*` (34 ids, incluidos `leaves_apple` → `apple_leaves`, sillas y mesas `big_oak` → `dark_oak`, troncos, hojas y tablones de olivo y palo de hierro por `variant`), `eplus:advanced_table` → `enchanters_bench:advanced_table` y `simplytea:tea_trunk`/`tea_sapling` → `steeped:*`. Ya no cae a aire ningún id de estos mods.
- **Waystones**: `waystones:waystone` se conserva cuando el mod está instalado, con `base=true/false` → `half=lower/upper`; sin Waystones sigue cayendo a aire.
- GameTests: comprobaciones de conversión de los nuevos ids y fallo si alguno de esos namespaces cae a aire.

## [0.0.0-beta.11] - 2026-11-20

Fase A7, parte 1 (conversor de plantillas). No subida a CurseForge.

### Fixed

- **Bloques propios de AW2 en las plantillas**: `ancientwarfarestructure:*`, `ancientwarfareautomation:*` y `ancientwarfare:*` se convierten a `warhost:<ruta>` cuando ese bloque está registrado (tabla `namespace_mapping` en `block_equivalences_1_12.json`). Spawners, cofres de botín, urnas, mesas, bancos, ataúdes, tótems, etc. ya se colocan y reciben sus datos de tile entity; las reglas que acababan en aire bajan de ~57.100 a 4.989. `gate_proxy` sigue en aire a propósito (`keep_port_pending`): sin la regla `awGate` quedaría un bloque invisible e irrompible.
- **Ids vanilla 1.12** que acababan en aire: `mob_spawner`, `stone_slab2`, `double_stone_slab2`, variante `nether_brick` de las losas de piedra, `powered_repeater`, `unpowered_comparator`, `daylight_detector_inverted`, `lit_redstone_ore`, `quartz_ore`, `red_nether_brick`, `silver_glazed_terracotta` y `slime`. Ningún id `minecraft:` queda en aire.
- Red: `sendToPlayer` no envía payloads a conexiones sin el canal de Warhost (fallaba con el jugador simulado de los GameTests).
- GameTests: el test del paquete completo contaba cada plantilla dos veces (ahora 1.501); test de la mesa de ingeniería corregido (la ranura 0 del menú es la salida); nuevas comprobaciones de conversión del spawner y de `gate_proxy`.

## [0.0.0-beta.10] - 2026-11-18

### Changed

- **Waystones vuelve a ser dependencia opcional** (`type="optional"`, `[21.1.46,)`; en CurseForge `optionalDependency`). El conversor de plantillas no colocaba bloques de Waystones (cualquier id ajeno sin sustituto pasa a aire), así que la obligatoriedad de beta.9 no tenía efecto real en las plantillas; la compat real (colocar `waystones:waystone` cuando el mod está) sigue sin implementar.
- Assets: `assets/warhost_temp` migrado a `assets/warhost` (pack de Mohawky y créditos en `assets/warhost/template`), retirados los `.lang` heredados y los duplicados; jar de 85 a 74 MB.

## [0.0.0-beta.9] - 2026-11-11

### Changed

- **Waystones pasa a dependencia obligatoria** (`[21.1.46,)`) en `neoforge.mods.toml`; las plantillas de pueblos y santuarios usan sus bloques. Relación `requiredDependency` añadida en `project.env` para CurseForge.

## [0.0.0-beta.8] - 2026-11-11

### Fixed

- Structure: `placeInSurvival` del original (1.12): el builder por ticks solo coloca bloques que no son aire y tienen ítem (o son fluidos).

## [0.0.0-beta.7] - 2026-11-11

### Fixed

- `torque.json` (zh_cn) del manual: JSON válido (salto de línea y tabulador dentro de una cadena).
- Retirado el parámetro `bus` obsoleto de las 24 anotaciones `@EventBusSubscriber` (avisos de deprecación).

## [0.0.0-beta.6] - 2026-11-10

### Added

- Idiomas: JSON de 12 idiomas (es_es, es_mx, pt_br, fr_fr, de_de, it_it, ru_ru, pl_pl, ja_jp, ko_kr, zh_cn, zh_tw) con las 1550 claves de `en_us`; `nl_nl` parcial. Retirados los `.lang` heredados de 1.12.
- Items de bandera de protección y decorativa con textura y modelo propios.

### Fixed

- Arranque: el renderer de NPC usaba `PlayerModel` en las capas de armadura (fallo "Can't find part ear" al recargar recursos); ahora `HumanoidModel`.
- Bloque banco: retiradas las entradas multipart con `axis=y` que provocaban 96 excepciones de modelo.
- Ataúdes: el atlas de bloques incluye `textures/model/structure`.
- Skins de NPC: `skin_pack.meta` con espacios iniciales provocaba rutas de recurso inválidas.
- Banderas: render con el modelo de estandarte de vanilla y textura por facción.
- Nombres de NPC: la facción se sincroniza al cliente (claves crudas `entity.warhost..*.name`).
- NPC montados: el cuerpo sigue el giro de la montura (sin verificar en juego).

## [0.0.0-beta.5] - 2026-11-07

- Core: pantallas fieles al original (mesa de investigación, libro de investigación, selección de cola, mesa de ingeniería, mochila, herramienta de info, manual con páginas) y retirada real de slots en `ContainerBase`.
- Structure: cola de construcción original (`StructureBuilder` por fases + `StructureBuilderTicked`), ciclo de vida de `TileStructureBuilder`, entidades en plantillas (`TemplateRuleEntity`).
- Assets: modelos/blockstates de bloques e items que faltaban, 3 texturas de town_hall extraídas del xcf original, 202 sonidos y 199 eventos de sonido de structure añadidos.

## [0.0.0-beta.4] - 2026-11-07

### Added

- **Port completo de Ancient Warfare 2 (A1–A6)**: worldgen y pueblos, validadores de terreno y bordes, comandos `/warhost awstructure`; bloques, tiles, ítems, contenedores, GUIs, renders y puertas de structure; NPC (entidades, IA, facciones, órdenes, comercio, skins, GUIs); automation (worksites, torque, almacén, buzón, chunkloaders); vehicle (21 tipos, munición, pathing, modelos, GUIs); core (investigación, mochila, recetas, utilidades).
- Tabla de ids de ítem 1.12 → 1.21 y mapeo de clases de entidad para los datos heredados.

### Fixed

- Ítems de vehículo registrados fuera del evento de registro; clase de cliente cargada en servidor dedicado.

### Notes

- `compileJava` sin errores y `runServer` con arranque limpio. Sin probar en cliente. Sin publicar.

## [0.0.0-beta.3] - 2026-10-30

### Changed

- **Variables de CurseForge**: `docs/curseforge/project_vars.md` pasa a `docs/curseforge/project.env` (formato env: `PROJECT_ID`, `GAME_VERSIONS`, `RELEASE_TYPE`, `RELATIONS`). La documentación genérica se centraliza en `codex-docs/reference/CURSEFORGE.md` y los scripts de subida y consulta leen el nuevo fichero.
- **Sin cambios en el mod**: solo documentación y tooling. Versión **exenta de subida a CurseForge** (no hay JAR nuevo que publicar); se versiona por ser un cambio de proceso importante.

## [0.0.0-beta.2] - 2026-10-29

### Changed

- **Tokens de CurseForge**: el token de subida y la clave Core ya no se guardan en `docs/curseforge/project_vars.md`; se leen de las variables de entorno de usuario `API_MOD_UPLOAD_CURSEFORGE` y `API_MOD_GET_CURSEFORGE`. Los scripts de subida y consulta se han adaptado y la documentación se ha actualizado.
- **Sin cambios en el mod**: solo documentación y tooling. Versión **exenta de subida a CurseForge** (no hay JAR nuevo que publicar); se versiona por ser un cambio de proceso importante.
