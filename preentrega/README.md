# Arácnido Store - Sistema de gestión

Aplicación hecha en Java puro (sin frameworks y sin base de datos) para gestionar un catálogo de productos y crear pedidos. Es la preentrega de la materia de backend.

## Requisitos cumplidos

- **Tipos de datos:** `int` (ids, cantidades, stock), `double` (precios), `String` (nombres y descripciones) y `boolean` (control del menú).
- **Colecciones:** `ArrayList<Producto>`, `ArrayList<LineaPedido>` y `ArrayList<Pedido>`.
- **POO:** clases `Producto`, `Pedido`, `LineaPedido`, `ProductoService`, `PedidoService`, `MenuProducto`, `MenuPedido` y `Main`, con atributos privados y getters y setters. El `Scanner` y los services se crean una sola vez en `Main` y se pasan por constructor a los menús.
- **Herencia y polimorfismo:** `Bebida` y `Comida` extienden `Producto`, cada una con su propio atributo (`volumenLitros` y `fechaVencimiento`), y se listan junto a los productos comunes.
- **Excepciones:** dos excepciones propias, `ProductoNoEncontradoException` (buscar, actualizar o eliminar un producto que no existe) y `StockInsuficienteException` (pedir más de lo que hay o cargar un stock negativo). También se usa `IllegalArgumentException` para datos inválidos (nombre vacío o precio menor o igual a 0). Las validaciones están en `util.Validador` y el `try/catch` que muestra el mensaje está en `Main`.
- **Paquetes por capa:** `model`, `service`, `ui`, `exception` y `util`.
- **Archivos de texto:** el catálogo y los pedidos se guardan en `productos.txt` y `pedidos.txt` al salir, y se cargan solos la próxima vez que se ejecuta.
- **Estadísticas:** valor total del inventario, total facturado y producto más pedido (opción 7).
- **Orden del listado:** por nombre, precio o stock (opción 2).
- **Alertas de stock bajo:** aviso al arrancar y después de confirmar un pedido, más un detalle de los productos con stock bajo o agotados (opción 8).

## Organización del código

Todo está en la carpeta `src/`, agrupado por función:

- `Main.java`: arranca el programa.
- `DatosEjemplo.java`: carga el catálogo y los pedidos de ejemplo.
- `model/`: `Producto`, `Bebida`, `Comida`, `Pedido` y `LineaPedido`.
- `service/`: `ProductoService`, `PedidoService` y las clases que guardan y cargan los archivos de texto.
- `ui/`: `MenuProducto` y `MenuPedido`, que piden datos y muestran resultados, sin lógica de negocio.
- `exception/`: las dos excepciones propias.
- `util/`: `Validador`, con las validaciones y la lectura por consola (si el dato es inválido, vuelve a pedirlo).

## Cómo correrlo

Requiere Java 18 o superior.

Desde VS Code: abrí la carpeta del proyecto, abrí `src/Main.java` y usá el botón "Run" que aparece sobre el método `main`.

Desde la terminal, dentro de la carpeta `src/`:

```
javac -d ../out Main.java DatosEjemplo.java exception/*.java model/*.java service/*.java ui/*.java util/*.java
java -cp ../out Main
```

## Catálogo de ejemplo

Al arrancar, `DatosEjemplo.java` carga un catálogo con temática arácnida y tres pedidos ya confirmados (uno genérico, uno de comida y uno de bebidas). Así las opciones 2 y 6 del menú muestran datos desde el primer momento.

## Menú

```
1) Agregar producto
2) Listar productos
3) Buscar/Actualizar producto
4) Eliminar producto
5) Crear un pedido
6) Listar pedidos
7) Ver estadísticas
8) Ver alertas de stock bajo
9) Salir
```

El sistema avisa solo cuando algún producto queda con stock bajo: al arrancar y justo después de confirmar un pedido que baje el stock.

## Autora

Katherine Cobos
