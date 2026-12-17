# solidmarkett

Aplicación de escritorio en JavaFX para registrar y seguir pedidos por encargo de zapatillas en **solidmarkett**: personalizadas, running y urbanas. Usa MVC, DAO y MySQL con JDBC.

## Respuestas al formulario

**1. Nombre del negocio y descripción**

solidmarkett es un taller de zapatillas por encargo que fabrica pares en tres modelos: personalizadas, running y urbanas. Registra cada pedido con su cliente, fecha de entrega, estado y número de pares, calcula el valor según el tipo y permite buscarlo, filtrarlo, editarlo o eliminarlo.

**2. Elemento principal, datos comunes y tipos (C1)**

Elemento principal: `Pedido`, clase abstracta. Datos comunes: código, cliente, fecha de entrega y estado.

- Personalizadas: pares (1 a 30) y diseño personalizado (Sí / No).
- Running: pares (1 a 30) y amortiguación (lista: Baja, Media, Alta).
- Urbanas: pares (1 a 30) y modelo (lista: Clásico, Skate, Trekking).

**3. Valor calculado y regla de cálculo de cada tipo (C2)**

- Personalizadas: pares × $45.000, más $8.000 por par si tiene diseño personalizado.
- Running: pares × $60.000, más por par según la amortiguación: Baja $0, Media $6.000, Alta $12.000.
- Urbanas: pares × ($40.000 + recargo por modelo: Clásico $0, Skate $5.000, Trekking $10.000).

**4. Comportamiento común y tipos que lo comparten (C3)**

El método `costoRecargo()` está definido en la interfaz `Recargable`, que comparten Personalizadas y Running.

**5. Entidad relacionada y sus datos (C4)**

`Cliente`: nombre (hasta 60 caracteres) y teléfono (8 a 15 dígitos, puede empezar con +). Relación 1:N: un cliente tiene muchos pedidos, mediante la clave foránea `pedido.id_cliente`.

**6. Identificador único: formato y dos ejemplos válidos (C5)**

Formato `SM-0000`: las letras SM, un guion y cuatro dígitos. Ejemplos válidos: `SM-0001` y `SM-0152`. Es la clave primaria y no se puede editar después de crear el pedido.

**7. Valores del estado, en orden (C6)**

1. Recibido (`RECIBIDO`)
2. En producción (`EN_PRODUCCION`)
3. Listo para retiro (`LISTO_PARA_RETIRO`)
4. Entregado (`ENTREGADO`)

Todo pedido nuevo se registra en Recibido.

**8. Límite de elementos por entidad relacionada (R2) y capacidad máxima por tipo (R3)**

No aplica.

## Requisitos cubiertos

| Requisito | Dónde |
|---|---|
| C1 Clase abstracta con subtipos y datos propios | `Pedido` (abstracta y sellada); `Personalizadas`, `Running`, `Urbanas` |
| C2 Cálculo del valor con regla propia por subtipo | `calcularValor()` en cada subtipo |
| C3 Interfaz compartida | `Recargable`, implementada por `Personalizadas` y `Running` |
| C4 Relación 1:N | `cliente` 1 → N `pedido` (clave foránea `id_cliente`) |
| C5 Código con formato, único y no editable | `Validador.codigo`; clave primaria `pedido.codigo` |
| C6 Estados ordenados, se registra en el primero | `Pedido.Estado`; alta en `RECIBIDO` |
| C7 Validaciones | `Validador` y restricciones `CHECK` en MySQL |
| RF1 a RF8 | Formulario modal, tabla, búsqueda en vivo, edición, eliminación con confirmación, campos según el tipo, un solo CSS, datos en MySQL |
| I1 a I4 | Colores propios, color por estado, filtro por tipo, indicadores de cantidad y total |

## Puesta en marcha (XAMPP)

1. Enciende **MySQL** y **Apache** en el panel de XAMPP.
2. Crea la base: en http://localhost/phpmyadmin, pestaña **Importar**, elige `sql/solidmarkett.sql` y pulsa **Continuar**.
3. Crea tu configuración local (no se sube a Git):

```powershell
Copy-Item config\db.properties.example config\db.properties
```

Edita `config\db.properties` con tu usuario y tu clave de MySQL. En XAMPP suele ser `db.usuario=root` con `db.clave=` vacía.

4. Ejecuta la aplicación con la clase `solidmarkett.Main` (en IntelliJ, el botón verde sobre `main`), o desde la terminal:

```powershell
.\mvnw.cmd javafx:run
```

## Estructura

- `modelo`: `Pedido` y sus subtipos, `Recargable` y `Cliente`.
- `validacion`: `Validador` y `ValidacionException`.
- `datos`: `Conexion`, `ClienteDAO` y `PedidoDAO`.
- `controlador`: ventana principal, formulario de pedido y nuevo cliente.
- `src/main/resources`: vistas FXML y la hoja de estilo `estilo.css`.
