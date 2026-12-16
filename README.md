# Kaiju
Proyecto Kaiju de Jean Lefiman y Corina Urrutia para la asignatura de Desarrollo de Aplicaciones Móviles DSY1105.

# Integrantes
- Jean Lefiman -> je.lefiman@duocuc.cl
- Corina Urrutia -> cor.urrutia@duocuc.cl

# Descripción
Kaiju desarrolla actividades vinculadas al comercio, los servicios y la gestión de productos. En su operación administra productos, materiales e insumos que deben ser recibidos, almacenados, utilizados o vendidos. Para apoyar su funcionamiento requiere disponer de información clara y actualizada sobre las cantidades disponibles, los movimientos de inventario y las necesidades de reposición.

# Funcionalidades
El proyecto cuenta con una arquitectura híbrida (persistencia local con Room + backend propio con Retrofit y JWT) e incluye las siguientes funcionalidades:
- **Inicio de Sesión:** Autenticación contra el backend mediante token JWT y control de acceso por roles.
- **Catálogo:** Muestra la lista de productos almacenados localmente con su nombre, descripción, stock, precio y foto referencial por categoría.
- **Detalle de Producto:** Muestra toda la información de un producto específico, su historial de movimientos y, si coincide con el nombre de un Pokémon, su ficha desde PokeAPI.
- **Agregar Producto:** Formulario con validaciones para registrar nuevos productos en el catálogo.
- **Agregar Movimiento:** Formulario con validaciones para registrar entradas o salidas de stock de un producto existente.
- **Alertas:** Pantalla con alertas de stock bajo asociadas a notificaciones cuando un producto cae bajo el mínimo configurado.
- **Gestión de Usuarios (CRUD):** Creación, visualización, edición y eliminación de usuarios conectados al backend propio, incluyendo conteo de administradores registrados.
- **Vibración + Animación:** Retroalimentación háptica y visual al validar formularios de registro.

# Endpoints Utilizados

## 1. Backend Propio (API REST Kaiju)
- **Repositorio del Backend:** [Enlace al repositorio del backend](https://github.com/nicolastapiarojas55-commits/Sonido-vivo-Backend)

| Método | Endpoint | Autenticación | Descripción |
| :--- | :--- | :--- | :--- |
| `POST` | `/auth/login` | Pública | Inicia sesión y devuelve el token JWT del usuario. |
| `GET` | `/usuarios` | `Bearer Token` | Obtiene el listado completo de usuarios registrados. |
| `GET` | `/usuarios/{id}` | `Bearer Token` | Obtiene el detalle de un usuario específico por su ID. |
| `POST` | `/usuarios` | `Bearer Token` | Crea un nuevo usuario en la base de datos. |
| `PUT` | `/usuarios/{id}` | `Bearer Token` | Actualiza los datos de un usuario existente. |
| `DELETE` | `/usuarios/{id}` | `Bearer Token` | Elimina un usuario por su ID. |
| `GET` | `/usuarios/conteo/admins` | `Bearer Token` (Rol Admin) | Retorna el total de usuarios con rol Administrador. |

## 2. API Externa — PokeAPI
- **URL Base:** `https://pokeapi.co/api/v2/`
- **Descripción:** API externa de solo lectura utilizada para consultar información, tipos e imágenes de Pokémon cuando el nombre o descripción de un producto coincide con uno.

| Método | Endpoint | Parámetros | Descripción |
| :--- | :--- | :--- | :--- |
| `GET` | `/pokemon` | `limit=2000`, `offset=0` | Obtiene el listado de nombres de Pokémon para detectar coincidencias al registrar productos. |
| `GET` | `/pokemon/{nombre}` | `nombre` (Path) | Consulta la información detallada e imagen del Pokémon encontrado. |

### Cómo se visualiza en la app
Al ingresar los datos de un producto a registrar, si se encuentra el nombre de un Pokémon en los apartados *Nombre*, *Descripción* o *Detalle*, al registrarse se muestra un mensaje de éxito con su imagen y se habilita una ficha especial en el detalle del producto:

<img width="324" height="710" alt="imagen" src="https://github.com/user-attachments/assets/61c755ba-3ea3-4fe6-986b-3bd138c4171e" />

<img width="316" height="706" alt="imagen" src="https://github.com/user-attachments/assets/9edbb54f-23a5-409b-8e86-263e09fb42df" />

# Cómo ejecutar el proyecto
1. **Clonar el repositorio:**
   ```bash
   git clone https://github.com/CodedbyMeTheGreatest/Kaiju.git


2. **Levantar el Backend:**
* Clona y ejecuta el servidor del backend (ver repositorio enlazado arriba) y verifica que la `baseUrl` de Retrofit en la app apunte a la IP/URL donde corre el servidor.


3. **Abrir el proyecto en Android Studio:**
* Selecciona **File > Open** y abre la carpeta del proyecto clonado.
* Espera a que Gradle sincronice todas las dependencias (Compose, Room, Retrofit, KSP, etc.).


4. **Compilar y Ejecutar:**
* Selecciona un emulador o dispositivo físico y presiona **Run** (`Shift + F10` en Windows/Linux).



# APK Firmado y Keystore (.jks)

Evidencia de la generación del paquete de distribución firmado (`app-release.apk`) junto con el archivo de almacén de llaves (`.jks`) utilizado por el equipo:

<img width="1153" height="440" alt="Captura de pantalla 2026-11-29 214102" src="https://github.com/user-attachments/assets/7bbe28af-2b2e-4a76-8640-7aa0be9b5c9b" />

<img width="1063" height="190" alt="imagen" src="https://github.com/user-attachments/assets/4c4dbc4e-3538-4f2a-98b0-ba25c536fef3" />


# Links

* **Drive:** https://drive.google.com/drive/u/2/folders/15_3Bf4qJ-SKR9NN41rxbhOCLvFJ9e2WN
* **Trello:** https://trello.com/b/xTEVOLtZ/kaijugrupox
* **Video de Presentación:** https://drive.google.com/file/d/1fKcFJaGFZK9VO1KCzHqrzOYDiuser99e/view?usp=drive_link
* **Informe Técnico:** https://docs.google.com/document/d/1L2k9RfGqEp42IQEo8yVlZV8T34xRAnUYI1kx_y2wQu0/edit?usp=drive_link
* **Informe de Cobertura:** https://docs.google.com/document/d/1VH1ZUXfDGuofR_uNbjt4TLt4PlO-xdeL6cTGu4X5biA/edit?usp=sharing

