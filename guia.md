# Misión EscanGasto: Implementación de Interfaz de Usuario

Se han desarrollado las pantallas de la aplicación **EscanGasto** utilizando Jetpack Compose, replicando fielmente el diseño moderno, limpio y profesional definido en la carpeta de recursos de diseño UI.

## 📋 Lista de Tareas Realizadas

1. **Ajuste de la Paleta de Colores (`Color.kt`)**: Incorporación de los colores del diseño "Serene" (Teal/Slate moderno, acentos cálidos tipo arena y fondos limpios).
2. **Personalización del Tema (`Theme.kt`)**: Mapeo de la gama de colores M3 personalizada para mantener la consistencia en todas las vistas y previsualizaciones.
3. **Desarrollo de las 6 Pantallas Clave**:
   - [HomeScreen.kt](file:///C:/Users/usuario/AndroidStudioProjects/EscanGasto/app/src/main/java/com/example/escangasto/ui/screens/HomeScreen.kt): Vista principal con tarjeta de gasto total, gráfico de dona dibujado a mano sobre `Canvas` y lista de tickets recientes.
   - [HistoryScreen.kt](file:///C:/Users/usuario/AndroidStudioProjects/EscanGasto/app/src/main/java/com/example/escangasto/ui/screens/HistoryScreen.kt): Historial de gastos completo con etiquetas agrupadoras por fecha y botones de filtro interactivos.
   - [ScanScreen.kt](file:///C:/Users/usuario/AndroidStudioProjects/EscanGasto/app/src/main/java/com/example/escangasto/ui/screens/ScanScreen.kt): Interfaz del escáner que simula la cámara con un cuadro de enfoque y línea de escaneo animada mediante transiciones infinitas de Compose.
   - [ConfirmationScreen.kt](file:///C:/Users/usuario/AndroidStudioProjects/EscanGasto/app/src/main/java/com/example/escangasto/ui/screens/ConfirmationScreen.kt): Formulario con campos de edición rápida para Comercio, Fecha, Hora y Monto, así como selección de categoría tipo "chips".
   - [StatsScreen.kt](file:///C:/Users/usuario/AndroidStudioProjects/EscanGasto/app/src/main/java/com/example/escangasto/ui/screens/StatsScreen.kt): Detalle estadístico de la categoría de Alimentación con un gráfico de líneas con gradiente dibujado en `Canvas`.
   - [ProfileScreen.kt](file:///C:/Users/usuario/AndroidStudioProjects/EscanGasto/app/src/main/java/com/example/escangasto/ui/screens/ProfileScreen.kt): Ajustes de perfil con selector de modo oscuro funcional e indicadores visuales descriptivos.
4. **Enrutamiento e Integración (`MainActivity.kt`)**: Configuración de `NavigationSuiteScaffold` y una máquina de estados básica para navegar entre pestañas, abrir el escáner y la pantalla de confirmación mediante clicks.

---

## 🏛️ Plan de Implementación (Arquitectura)

```mermaid
graph TD
    MA[MainActivity.kt] -->|Controla el estado| NavSuite[NavigationSuiteScaffold]
    NavSuite -->|Destino: HOME| HS[HomeScreen.kt]
    NavSuite -->|Destino: HISTORY| HiS[HistoryScreen.kt]
    NavSuite -->|Destino: QR| SS[ScanScreen.kt]
    NavSuite -->|Destino: STATS| StS[StatsScreen.kt]
    NavSuite -->|Destino: PROFILE| PS[ProfileScreen.kt]
    
    HS -->|Click en Ticket o FAB| CS[ConfirmationScreen.kt]
    HiS -->|Click en Gasto| CS
    SS -->|Click en Captura| CS
    CS -->|Guardar / Cancelar| HS
```

---

## 🚶 Walkthrough (Guía de Pruebas)

Puedes compilar y ejecutar la app en tu emulador o dispositivo físico Android para verificar el flujo de la siguiente manera:

1. **Dashboard principal (Home)**:
   - Al iniciar la aplicación verás el gasto del mes actual (`$1,245.50`) y un gráfico circular en forma de dona que representa los gastos.
   - El botón flotante **`+`** (FAB) te llevará directamente a la pantalla de **Escaneo de Ticket**.
2. **Escaneo de Ticket**:
   - Verás un fondo oscuro simulando la cámara, con una línea animada de color verde/azul que sube y baja constantemente.
   - Presiona el **botón blanco circular de obturación** abajo para simular una captura. Esto te redireccionará inmediatamente a la pantalla de **Confirmación**.
3. **Confirmación de Gasto**:
   - Visualiza la previsualización del ticket y edita el comercio, fecha u hora mediante los campos de texto estilizados.
   - Selecciona diferentes categorías usando los chips deslizables horizontalmente.
   - Presiona **Guardar Gasto** o **Cancelar** para regresar a la pantalla principal.
4. **Navegación general**:
   - Usa la barra de navegación inferior para cambiar entre las secciones **Historial** (gastos ordenados cronológicamente), **Estadísticas** (con un gráfico de tendencia suavizado) y **Perfil** (con un interruptor interactivo para Modo Oscuro).
