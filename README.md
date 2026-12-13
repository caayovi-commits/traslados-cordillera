# Mudanzas Traslados Cordillera

Aplicación de escritorio (JavaFX + MVC + DAO/Repository + MySQL) para gestionar los
servicios de una empresa de mudanzas: mudanzas residenciales, fletes y traslado de objetos especiales.

**Variante asignada:** R4 Descuento por cantidad · I3 Filtro por tipo

## Requisitos

- JDK 21 o superior
- Maven (incluido en IntelliJ IDEA)
- MySQL 8

## Cómo ejecutar

1. Crear la base de datos ejecutando `bd/script_traslados_cordillera.sql`
   (MySQL Workbench, o en consola: `mysql -u root -p --default-character-set=utf8mb4 < bd/script_traslados_cordillera.sql`).
2. Si su MySQL tiene otra clave u otro usuario, cambiarlos en
   `src/main/java/cl/cordillera/traslados/dao/ConexionBD.java` (constantes `USUARIO` y `CLAVE`).
3. Ejecutar: `mvn javafx:run` (o en IntelliJ: Maven → Plugins → javafx → javafx:run).

## Estructura

```
src/main/java/cl/cordillera/traslados/
├── App.java                  Clase de inicio (JavaFX)
├── modelo/                   Servicio (abstracta), MudanzaResidencial, Flete, ObjetoEspecial,
│                             Cliente, Asegurable (interfaz), enums y Validador
├── excepciones/              ValidacionException, AccesoDatosException
├── dao/                      Interfaces DAO, implementaciones MySQL y ConexionBD
├── repositorio/              ServicioRepository (único punto de acceso del controlador)
└── controlador/              PrincipalController, FormularioController
src/main/resources/cl/cordillera/traslados/
├── vistas/                   principal.fxml, formulario.fxml
└── css/estilos.css           Hoja de estilos propia
bd/                           Script SQL y MER normalizado
```

## Reglas del negocio (Caso 11)

Datos comunes: fecha, comuna de origen, comuna de destino y distancia (1 a 800 km). Todos los tipos suman **$900 por km**.

| Tipo | Datos propios | Costo del tipo | Monto asegurado (Asegurable) |
|---|---|---|---|
| Mudanza residencial | Ambientes (1–6), embalaje incluido (sí/no) | $70.000 × ambiente + $25.000 × ambiente con embalaje | $500.000 × ambiente ($800.000 si va embalado) |
| Flete | Peso (1–1.500 kg), ayudantes (0–3) | $30.000 + $40 × kilo + $20.000 × ayudante | No aplica |
| Objeto especial | Objeto (piano/caja fuerte/obra de arte), pisos por escalera (0–10) | $120.000 piano, $90.000 caja fuerte, $150.000 obra de arte + $15.000 × piso | Piano $3.000.000, caja fuerte $2.000.000, obra de arte $5.000.000 |

- **Código:** `TC-` + `MU`/`FL`/`OE` + 4 dígitos (ej: `TC-MU0019`); único y no editable.
- **Estados:** Agendado → En ruta → Entregado → Cerrado (se registra en Agendado).
- **R4:** si un cliente tiene 3 o más servicios, el costo de cada uno baja un 10 %.
- **I3:** selector Todos / Mudanza residencial / Flete / Objeto especial combinado con la búsqueda.
