# Corredora de Seguros Médicos VidaPlena

---

## 1. Identificación del equipo

| | |
|---|---|
| **Integrantes** | 1. _[Diego Molina]_ <br> 2. _[Completar nombre]_ <br> 3. _[Completar nombre]_ |
| **Negocio** | Corredora de Seguros Médicos VidaPlena |
| **Tecnologías** | Java 21 · JavaFX 17 + Scene Builder (FXML) · Maven · MySQL (JDBC) |

---

## 2. Descripción del negocio

VidaPlena es una corredora de seguros médicos que administra la emisión, actualización y seguimiento de pólizas de salud para clientes particulares, en tres planes: **Básico**, **Normal** y **Premium**.

**Problema actual:** el registro manual provoca errores en el cálculo de primas mensuales, códigos de póliza duplicados y falta de control sobre el estado de vigencia de cada contrato.

**Solución:** una aplicación de escritorio que centraliza clientes y pólizas, valida todos los datos de entrada y calcula automáticamente la prima mensual según el plan seleccionado.

---
### 3.1 Vista Principal — Administración de Seguros

Tabla con todas las pólizas (código, tipo, cliente con RUT, estado y prima mensual), buscador por código, RUT o nombre, y botones **Agregar**, **Actualizar** y **Borrar**.

![alt text](image.png)

### 3.2 Vista Agregar Seguro

Formulario con datos del cliente, datos del seguro (código sugerido, cobertura y descripciones según el plan, estado inicial «Solicitud») y campos específicos según el tipo elegido, con la prima estimada en tiempo real.

![alt text](image-1.png)

### 3.3 Vista Actualizar Seguro

Misma estructura que Agregar, cargada con los datos de la póliza seleccionada. Permite editar código, tipo, estado y datos específicos.

![alt text](image-2.png)

---

### 4.1 Flujo general de la aplicación

```mermaid
flowchart TD
    A([Inicio]) --> B[Vista Principal<br/>carga pólizas desde MySQL]
    B --> C{¿Qué desea hacer el usuario?}

    C -->|Buscar| D[Filtrar tabla por<br/>código, RUT o nombre]
    D --> B

    C -->|Agregar| E[Abrir vista Agregar Seguro]
    E --> E1[Ingresar datos del cliente]
    E1 --> E2[Elegir tipo de seguro<br/>Básico, Normal o Premium]
    E2 --> E3[Completar datos específicos<br/>y ver prima estimada]
    E3 --> E4{¿Datos válidos?}
    E4 -->|No| E5[Mostrar mensaje indicando<br/>qué corregir]
    E5 --> E3
    E4 -->|Sí| E6[Registrar cliente si no existe<br/>y guardar póliza en estado Solicitud]
    E6 --> B

    C -->|Actualizar| F{¿Hay una fila seleccionada?}
    F -->|No| F1[Aviso: seleccione un registro]
    F1 --> B
    F -->|Sí| G[Abrir vista Actualizar Seguro<br/>con datos cargados]
    G --> G1[Editar campos y/o estado]
    G1 --> G2{¿Datos válidos?}
    G2 -->|No| G3[Mostrar mensaje de validación]
    G3 --> G1
    G2 -->|Sí| G4[Actualizar póliza en MySQL]
    G4 --> B

    C -->|Borrar| H{¿Hay una fila seleccionada?}
    H -->|No| H1[Aviso: seleccione un registro]
    H1 --> B
    H -->|Sí| H2{¿Confirma la eliminación?}
    H2 -->|No| B
    H2 -->|Sí| H3[Eliminar póliza de MySQL]
    H3 --> B

    C -->|Cerrar ventana| Z([Fin])
```

### 4.2 Flujo de validación al guardar una póliza

```mermaid
flowchart TD
    A([Usuario presiona Guardar]) --> B{¿Campos obligatorios completos?}
    B -->|No| X[ValidacionException:<br/>indica el campo faltante]
    B -->|Sí| C{¿RUT, teléfono y correo<br/>con formato válido?}
    C -->|No| X
    C -->|Sí| D{¿Código con formato POL-000000?}
    D -->|No| X
    D -->|Sí| E{¿Valores numéricos<br/>dentro de rango?}
    E -->|No| X
    E -->|Sí| F{¿Código ya existe en la BD?}
    F -->|Sí| X
    F -->|No| G[Calcular prima mensual<br/>según el tipo de seguro]
    G --> H[(Guardar en MySQL)]
    H --> I([Mensaje: Registro exitoso])
    X --> J([Alerta de validación al usuario])
```

### 4.3 Ciclo de vida del estado de una póliza

```mermaid
stateDiagram-v2
    [*] --> Solicitud : Póliza nueva
    Solicitud --> Activa : Avanza
    Activa --> Cerrada : Avanza
    Cerrada --> [*]
    note right of Cerrada
        Una póliza Cerrada no se puede
        editar ni eliminar
    end note
```

---

## 5. Modelo de datos y tipos de seguro

### Clase abstracta base `Seguro` (implementa `CalculablePrima`)

Datos comunes: `id`, `codigo` (formato `POL-000000`), `cliente`, `descripcionGeneral`, `descripcionDetallada`, `porcentajeCobertura` y `estado`.

| Subtipo | Datos propios | Rango / opciones |
|---|---|---|
| **SeguroBasico** | `topeConsultasAnuales`<br>`copagoFijoConsulta` | 1 a 12 consultas anuales<br>$2.000 a $15.000 CLP |
| **SeguroNormal** | `cantidadEspecialidades`<br>`incluyeUrgenciaDental` | 1 a 10 especialidades<br>Sí / No |
| **SeguroPremium** | `montoReembolsoAnualUF`<br>`coberturaInternacional` | 50 a 1.000 UF anuales<br>Sí / No |

Cobertura asignada por plan: **Básico 50 %** · **Normal 75 %** · **Premium 100 %**.

### Interfaz `CalculablePrima`

Contrato común para los tres subtipos:

- `calcularPrimaMensual()`
- `obtenerResumenCobertura()`
- `estaVigente()`

### Entidad `Cliente` (relación 1:N con las pólizas)

| Atributo | Validación |
|---|---|
| `id` | Autoincremental en BD |
| `rut` | Formato chileno válido y único |
| `nombreCompleto` | Mínimo 3 caracteres |
| `telefono` | Exactamente 9 dígitos numéricos |
| `correo` | Formato de email válido |

Un cliente puede tener muchas pólizas (`poliza_seguro.cliente_id` → `cliente.id`).

### Esquema de base de datos (`mibase`)

```mermaid
erDiagram
    CLIENTE ||--o{ POLIZA_SEGURO : tiene
    CLIENTE {
        int id PK
        string rut UK
        string nombre_completo
        string telefono
        string correo
    }
    POLIZA_SEGURO {
        int id PK
        string codigo UK
        int cliente_id FK
        string tipo
        string descripcion_general
        text descripcion_detallada
        double porcentaje_cobertura
        string estado
        int tope_consultas_anuales
        double copago_fijo_consulta
        int cantidad_especialidades
        boolean incluye_urgencia_dental
        boolean cobertura_internacional
        int monto_reembolso_anual_uf
        double prima_mensual
    }
```

---

## 6. Cálculo de la prima mensual

Cada subtipo sobrescribe el cálculo de forma polimórfica:

| Plan | Fórmula |
|---|---|
| **Básico** | `$18.000 + ($1.200 × topeConsultasAnuales) − (20 % × copagoFijoConsulta)` · piso mínimo **$12.000** |
| **Normal** | `$32.000 + ($2.500 × cantidadEspecialidades)` + **$6.500** si incluye urgencia dental |
| **Premium** | `$55.000 + ($45 × montoReembolsoAnualUF)` + **$15.000** si incluye cobertura internacional |

---

## 7. Reglas de negocio y validaciones

- **Identificador único:** código con formato `^POL-[0-9]{6}$` (ej. `POL-100101`, `POL-204850`), no repetible en la base de datos. La app sugiere el siguiente código disponible.
- **Estado ordenado:** `EstadoPoliza` = **Solicitud → Activa → Cerrada**. Toda póliza nueva nace en *Solicitud*.
- **Excepciones:** `ValidacionException` (dominio), más control de `NumberFormatException` y `SQLException`. Ningún campo obligatorio queda vacío y se informa exactamente qué corregir.
- **Datos ficticios:** el sistema trabaja solo con datos ficticios ingresados localmente, sin servicios externos.

### Variantes de reglas (activables en `ControladorSeguros`)

| Regla | Descripción |
|---|---|
| **R1** | El estado solo puede avanzar en orden; una póliza *Cerrada* no se edita ni se elimina |
| **R2** | Máximo **5 pólizas** por cliente |
| **R3** | Capacidad máxima de **20 pólizas no cerradas** por tipo de seguro |
| **R4** | **10 % de descuento** automático a clientes con 3 o más pólizas |
