# ⚔️ RPG Battle Engine — Java

Motor de combate RPG por turnos para consola, escrito en **Java puro**. Es mi primer proyecto grande en Java y lo uso para aprender a fondo programación orientada a objetos, diseño de software y buenas prácticas.

La idea es construir un núcleo de juego sólido (combate, personajes, objetos, progresión y guardado) antes de pasar a una versión gráfica al estilo de los RPG clásicos de 16/32 bits.

> 🚧 **Estado:** en desarrollo activo. Ver [Hoja de ruta](#️-hoja-de-ruta).

<!-- 📸 Agrega aquí una captura o GIF de una pelea en la consola:
![Combate en consola](docs/combate.png)
-->

---

## ✨ Características

### Combate por turnos
- **Combate grupal:** el jugador puede enfrentarse a grupos de 1 a 3 enemigos y elegir a quién atacar.
- **Dos tipos de daño**, físico y mágico, modelados con un `enum` (`TipoDano`).
- **Recursos separados:** los ataques consumen **maná**, **energía** o ambos.
- **Mitigación por defensa** con la fórmula `daño × 100 / (100 + defensa)`. Más defensa siempre reduce el daño, pero nunca lo anula por completo.
- **Equipamiento:** armas, escudos y armaduras suman bonos de daño y defensa.

### Pasivas de clase (patrón *Template Method*)
`BaseDePersonaje` define métodos "gancho" vacíos que cada clase sobrescribe para tener su propia habilidad pasiva, sin tocar el motor de combate:

| Gancho | Se dispara… | Ejemplo |
|---|---|---|
| `evaluarPasivaAlAtacar` | antes de enviar el daño | **Enano:** +50 % de daño con la vida al 30 % o menos |
| `evaluarPasivaAlRecibirDano` | antes de aplicar la defensa | **Elfo:** 25 % de probabilidad de esquivar ataques físicos |
| `evaluarPasivaInicioTurno` | al empezar cada turno | **Mago:** regenera maná cada turno |
| `ejecutarPasivaDeArea` | en el turno del enemigo | **Dragón:** su aura quema al jugador cada turno |

### Efectos de estado
Sistema de efectos con duración en turnos (`Efecto` + `enum TipoEfecto`):
- **Veneno:** daño al inicio de cada turno. Lo aplica la *Poción Sospechosa*, una trampa del cofre de oro.
- **Debilidad:** el personaje hace un porcentaje menos de daño mientras dura.
- **Aturdimiento:** el personaje pierde su turno.
- **Antídoto:** elimina el veneno activo.

Los efectos se acumulan, cada uno con su propia duración, y se retiran solos al agotarse.

### IA enemiga
`IAEnemigo` decide la acción de cada enemigo según la situación del combate:
- Compara su **nivel** con el del jugador: un enemigo muy inferior puede entrar en **pánico** y perder el turno.
- Si su vida baja del 25–30 % y tiene pociones, **se cura**.
- Si el jugador está débil, remata con su **ataque especial**.

### Enemigos especiales
- **Dragón de las Cumbres:** jefe con dos variantes aleatorias (físico o corrompido por cristales mágicos) y un aura de daño constante.
- **Esqueleto:** 30 % de probabilidad de **resucitar** con toda su vida al morir.

### Exploración y botín
Al avanzar puede pasar una de tres cosas: **emboscada** (40 %), **cofre** (30 %) o camino despejado (30 %).

| Cofre | Probabilidad | Contenido |
|---|---|---|
| 🪵 Madera | 50 % | Pociones básicas |
| 🥈 Plata | 35 % | Elixires y pociones medianas |
| 🥇 Oro | 15 % | Pociones mayores… y a veces una trampa |

### Progresión
Sistema de experiencia con curva creciente: cada nivel pide más XP que el anterior. Al subir de nivel aumentan la vida y el maná máximos y el personaje se restaura por completo.

### Guardado de partidas (SQLite)
La clase `Datos/BaseDeDatos` guarda y carga partidas en una base de datos **SQLite** mediante JDBC:
- Progreso de la historia (capítulo, misión y eventos ocurridos).
- Estadísticas de cada personaje.
- Mochila con objetos y cantidades.
- Guardado completo en una **transacción**: se guarda todo o nada, para evitar partidas corruptas.

El esquema de tablas está en [`schema.sql`](schema.sql).

---

## 🧙 Personajes

**Jugables:** Guerrero · Mago · Orco

**Implementados:** Goblin · Elfo · Enano · Vaquero · Esqueleto · Dragón · Nigromante *(en diseño)*

Todos heredan de la clase abstracta `BaseDePersonaje`.

---

## 🛠️ Conceptos aplicados

- Programación orientada a objetos: **herencia, polimorfismo, composición y encapsulamiento**.
- Clases abstractas y el patrón de diseño **Template Method**.
- **Enums** para los tipos de daño, efectos y acciones de la IA, en lugar de strings, para que los errores aparezcan al compilar y no durante el juego.
- Principio **"Tell, Don't Ask"**: cada poción aplica su propio efecto sobre el personaje.
- **Separación de responsabilidades:** menú de consola (`IU`), lógica (`Motor`), modelo (`Personajes`, `Objetos`) y persistencia (`Datos`) en paquetes distintos.
- Validación de entradas para que el juego no se cierre con datos inválidos.
- **SQL y JDBC:** claves foráneas, restricciones `CHECK`, `PreparedStatement` y transacciones.

---

## 📁 Estructura del proyecto

```
src/
├── Datos/        → Persistencia: BaseDeDatos (SQLite vía JDBC)
├── IU/           → Menús de consola (MenuSeleccion)
├── Motor/        → Bucle de combate (Pelear), IA enemiga, generador de enemigos
├── Objetos/      → Armas, armaduras, pociones y cofres
├── Personajes/   → BaseDePersonaje, clases jugables, enemigos, ataques, efectos y XP
├── Main.java
├── PruebaAntidoto.java   → Prueba del veneno y el antídoto
└── PruebaDebilidad.java  → Prueba de la debilidad y su duración
schema.sql        → Esquema de la base de datos
```

---

## ▶️ Cómo ejecutarlo

**Requisitos**
- Java **17** o superior.
- El driver [`sqlite-jdbc`](https://github.com/xerial/sqlite-jdbc) (solo para el guardado de partidas).

**Desde IntelliJ IDEA**
1. Clona el repositorio y ábrelo como proyecto.
2. Agrega el `.jar` de `sqlite-jdbc` en *File → Project Structure → Libraries*.
3. Ejecuta `Main.java`.

**Desde la terminal**
```bash
javac -d out -cp "sqlite-jdbc.jar" $(find src -name "*.java")
java -cp "out:sqlite-jdbc.jar" Main      # En Windows usa ";" en lugar de ":"
```

> Por ahora `Main` ejecuta una prueba del sistema de guardado. La partida completa (menú → combate → exploración) está en la hoja de ruta.

---

## 🗺️ Hoja de ruta

- [x] Combate por turnos contra grupos de enemigos
- [x] Pasivas de clase, efectos de estado e IA enemiga
- [x] Cofres con rareza y exploración aleatoria
- [x] Tipos de daño y efectos con `enum`
- [x] Validación de entradas del jugador
- [x] Base de datos para guardar partidas
- [x] Unificar el cálculo de daño físico y mágico en un solo método
- [x] Antídoto, debilidad y pociones envenenadas funcionales
- [ ] Críticos con contador de rachas y crítico especial
- [ ] Interfaz `Item` para guardar armas y armaduras en la mochila
- [ ] Bucle principal completo: menú → elegir clase → salas → jefe final
- [ ] Enemigos que escalan con el progreso del jugador
- [ ] Conectar el guardado con la partida real
- [ ] Diálogos e historia cargados desde JSON
- [ ] Versión gráfica (libGDX)

---

## 👤 Autor

Desarrollado por **[materde45](https://github.com/materde45)** como proyecto de aprendizaje de Java.