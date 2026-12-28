# 📦 Servientrega — Sistema Logístico Cliente–Servidor

Sistema de gestión logística para una empresa de mensajería, desarrollado en
**Java (Swing)** con una arquitectura **cliente–servidor** sobre **sockets TCP**
y el patrón **Modelo–Vista–Controlador (MVC)**. Permite registrar guías en
bodega, despacharlas en rutas a los mensajeros, confirmar entregas y registrar
novedades, con **persistencia en archivo de texto** y una interfaz gráfica
moderna.

> Proyecto académico — Programación orientada a objetos / Estructuras y
> comunicaciones en red. Autor: **Johan Garavito**.

---

## English overview

Academic desktop software simulating parcel logistics. A Java Swing warehouse client and courier client communicate with a central server over TCP sockets; MVC separates UI, communication and domain logic. The repository includes a runnable JAR, JavaDoc, manuals and a custom Java test suite, including end-to-end client/server tests. It is an educational simulation, not an official commercial Servientrega application.

## Vista previa de la interfaz

Formulario de recepción de bodega renderizado desde los componentes Swing del proyecto en modo de demostración sin conexión al servidor, con dimensiones y valor de un paquete ficticio. Se adaptó únicamente el contenedor de captura para visualizar el panel sin una pantalla física; no se modificó el código del repositorio.

![Formulario de registro de paquete con cálculo de volumen y flete de ejemplo](docs/screenshots/warehouse.png)

## ✨ Características

- **Arquitectura cliente–servidor** real sobre sockets TCP (puerto `5000`): un
  Servidor Central mantiene el estado y varias estaciones de trabajo se conectan
  como clientes.
- **Patrón MVC** con capas separadas: `modelo`, `vista`, `controlador`,
  `servidor` y `util`.
- **Dos estaciones de trabajo gráficas**:
  - 🏢 **Bodega** — recepción de guías, despacho de rutas y trazabilidad del inventario.
  - 🛵 **Mensajero** — ruta asignada, confirmación de entregas y registro de novedades.
- **Cálculo de flete en tiempo real** y previsualización de volumen al registrar.
- **Estados de guía** con transiciones controladas: `EN_BODEGA`, `EN_REPARTO`,
  `ENTREGADO`, `REPROGRAMADO`, `EN_CUSTODIA_DEVOLUCION`.
- **Persistencia** automática en `datos_servientrega.txt` (texto plano, con
  saneamiento de delimitadores).
- **Interfaz moderna**: tarjetas, chips de estado, indicadores clave, búsqueda en
  vivo, tipografía y paleta corporativa.
- **Suite de pruebas** propia (unitarias, de propiedad e integración) sin
  dependencias externas.
- **Documentación JavaDoc** completa en español.

---

## 🧱 Arquitectura

```
┌─────────────────────┐        TCP 5000        ┌──────────────────────────┐
│   Estación Bodega    │ ─────────────────────▶ │                          │
│  (VistaBodega)       │ ◀───────────────────── │     Servidor Central     │
└─────────────────────┘                         │   (ServidorCentral)      │
                                                 │                          │
┌─────────────────────┐        TCP 5000         │  ┌────────────────────┐  │
│  Terminal Mensajero  │ ─────────────────────▶ │  │  GestorLogistica   │  │
│  (VistaMensajero)    │ ◀───────────────────── │  │  (estado + lógica) │  │
└─────────────────────┘                         │  └─────────┬──────────┘  │
                                                 └────────────┼─────────────┘
                                                              ▼
                                                   datos_servientrega.txt
```

Cada vista posee un `ControladorCliente` que abre el socket, envía una trama de
texto y recibe una respuesta. El `ManejadorCliente` (un hilo por conexión en el
servidor) interpreta la trama, invoca la operación correspondiente sobre el
`GestorLogistica` compartido y devuelve la respuesta.

### Estructura del proyecto

```
Servientrega/
├── src/
│   ├── modelo/          # Entidades y lógica de negocio (Guia, Paquete, Ruta, GestorLogistica, ...)
│   ├── vista/           # Interfaces Swing (VistaBodega, VistaMensajero) y componentes de UI
│   │   └── componentes/ # Sistema de diseño: Tema, botones, tablas, tarjetas, iconos...
│   ├── controlador/     # ControladorCliente (comunicación con el servidor)
│   ├── servidor/        # ServidorCentral y ManejadorCliente (sockets + protocolo)
│   ├── principal/       # Puntos de entrada: Lanzador, MainBodega, MainMensajero
│   └── util/            # Utilidades: PaletaColores, UtilTexto, UtilImagen
├── test/prueba/         # Pruebas unitarias, de propiedad e integración
├── recursos/            # Imágenes (logo e iconos)
├── JavaDoc/             # Documentación HTML generada (abrir JavaDoc/index.html)
├── Manuales y diseños/  # Manuales en PDF y diagramas de diseño
├── dist/                # JAR ejecutable + recursos + lanzador .bat
└── README.md
```

---

## 🚀 Ejecución rápida (JAR)

Requiere **Java 17 o superior** instalado.

1. Descarga la carpeta [`dist/`](dist/) (contiene `Servientrega.jar`, `recursos/`
   y `Servientrega.bat`).
2. Ejecuta el JAR:
   - **Windows:** doble clic en `Servientrega.bat`, o
   - **Consola:** desde dentro de `dist/`:
     ```bash
     java -jar Servientrega.jar
     ```
3. Se abre el **Centro de Control**. Desde ahí:
   1. **Iniciar servidor** (Servidor Central, puerto 5000).
   2. **Abrir bodega** y/o **Abrir mensajero** — se conectan automáticamente.

> ⚠️ La carpeta `recursos/` debe estar **junto al JAR** (las imágenes se cargan
> desde disco, de forma relativa al directorio de ejecución). El `.bat` ya se
> encarga de ejecutar desde la carpeta correcta.

---

## 🛠️ Compilar y ejecutar desde el código

Desde la raíz del proyecto:

```bash
# 1. Compilar
javac -encoding UTF-8 -d build/classes $(find src -name "*.java")
#  En PowerShell:
#  javac -encoding UTF-8 -d build\classes (Get-ChildItem -Recurse -Filter *.java -Path src).FullName

# 2a. Lanzador con menú (recomendado)
java -cp build/classes principal.Lanzador

# 2b. O cada componente por separado (en 3 terminales):
java -cp build/classes servidor.ServidorCentral   # primero el servidor
java -cp build/classes principal.MainBodega
java -cp build/classes principal.MainMensajero
```

### Generar el JAR

```bash
jar --create --file dist/Servientrega.jar --main-class principal.Lanzador -C build/classes .
```

### Generar el JavaDoc

```bash
javadoc -encoding UTF-8 -charset UTF-8 -d JavaDoc -private $(find src -name "*.java")
```

---

## 🔌 Protocolo de comunicación

Mensajes de texto delimitados por `|`. El servidor responde siempre con un sobre
`OK|...` en caso de éxito o `ERROR|mensaje` en caso de fallo.

| Comando             | Descripción                                        |
|---------------------|----------------------------------------------------|
| `REGISTRAR_PAQUETE` | Registra una nueva guía en bodega.                 |
| `LISTAR_GUIAS`      | Devuelve todas las guías del inventario.           |
| `LISTAR_MENSAJEROS` | Devuelve los mensajeros disponibles.               |
| `DESPACHAR_RUTA`    | Crea una ruta y pone sus guías en reparto.         |
| `ENTREGADO`         | Marca una guía como entregada.                     |
| `NOVEDAD`           | Registra un intento fallido y recalcula el estado. |
| `CONSULTAR_GUIA`    | Devuelve el detalle y el historial de una guía.    |

**Regla de novedades:** cada novedad incrementa el contador de intentos. Un motivo
`RECHAZADO`, o alcanzar el **tercer intento**, deja la guía en
`EN_CUSTODIA_DEVOLUCION`; en caso contrario queda `REPROGRAMADO`.

**Fórmula de flete:** `8500 + 1200 × peso(Kg) + 0.01 × valorDeclarado`.

---

## 🧪 Pruebas

La suite está en `test/prueba/` como programas estándar de Java (sin librerías
externas): pruebas de propiedad del modelo, un smoke test de datos semilla, una
prueba del protocolo y dos pruebas de integración cliente–servidor.

**Windows (PowerShell):**

```powershell
javac -encoding UTF-8 -d build/classes (Get-ChildItem -Recurse -Filter *.java -Path src).FullName
javac -encoding UTF-8 -cp build/classes -d build/test (Get-ChildItem -Recurse -Filter *.java -Path test).FullName
java -cp "build/classes;build/test" prueba.PruebaCalculoFlete
```

**Linux / macOS (shell):**

```bash
javac -encoding UTF-8 -d build/classes $(find src -name "*.java")
javac -encoding UTF-8 -cp build/classes -d build/test $(find test -name "*.java")
java -cp "build/classes:build/test" prueba.PruebaCalculoFlete
```

For a closer look at the integration scenarios, see [PruebaIntegracionControladorServidor](test/prueba/PruebaIntegracionControladorServidor.java) and [PruebaIntegracionExtremoAExtremo](test/prueba/PruebaIntegracionExtremoAExtremo.java).

> Las pruebas de integración abren el puerto `5000`; ciérrese cualquier Servidor
> Central en ejecución antes de correrlas.

---

## 📚 Documentación

- **JavaDoc navegable:** [`JavaDoc/index.html`](JavaDoc/index.html)
- **Manuales y diagramas:** carpeta [`Manuales y diseños/`](Manuales%20y%20dise%C3%B1os/)
  (manual de usuario, de programador, de instalación y diagramas de diseño).

---

## 🧰 Tecnologías

- **Java 17+** (desarrollado y probado con JDK 21)
- **Swing / AWT** para la interfaz gráfica
- **Sockets TCP** (`java.net`) para la comunicación
- **Persistencia** en archivo de texto plano
- Sin dependencias externas ni gestor de construcción

---

## 👤 Autor

**Johan Garavito**
Proyecto desarrollado con fines académicos.
