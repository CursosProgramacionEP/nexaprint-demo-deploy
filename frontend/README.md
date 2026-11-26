# NexaPrint · Frontend · Grupo 07

Interfaz React para los módulos 1 al 4, conectada al backend incluido en esta entrega.

## Ejecutar

```powershell
npm ci
npm run dev
```

Abre http://127.0.0.1:5173. El backend debe estar iniciado en localhost:8081.
El .env contiene VITE_API_URL=/api y el proxy de Vite dirige esas peticiones al servidor.

## Organización

- src/app/: rutas protegidas y catálogo de navegación.
- src/layouts/: navbar reutilizable, sidebar, logo y footer.
- src/modules/: páginas, formularios y servicios por funcionalidad.
- src/shared/: cliente de API, permisos, formatos, tema, carga de recursos y controles reutilizables.
- public/favicon.svg: icono de la impresora de NexaPrint.

Los servicios consumen la API; las respuestas simuladas solo existen en las pruebas de navegador.

## Funciones principales

Navbar fijo, sidebar plegable, temas uniformes en toda la aplicación, notificaciones según rol y modales de cuenta y contacto. Los campos muestran ejemplos debajo; los de contraseña no tienen ejemplos.

La recuperación usa un enlace enviado por Gmail. Se abre /restablecer-contrasena desde el correo, se valida el token y se solicita nueva contraseña y confirmación. Después de guardarla se borra la sesión local y se vuelve al login.

## Verificar y compilar

```powershell
npm test
npm run build
```

Las pruebas de navegador están en tests/browser-contract.cjs y tests/password-recovery.browser.cjs. Requieren Playwright y Microsoft Edge; FRONTEND_URL permite configurar el origen del servidor de desarrollo. No necesitan credenciales de usuarios ni correo real.

El proxy de Vite pertenece al arranque local. Al publicar la compilación, el servidor web debe dirigir /api al backend o VITE_API_URL debe apuntar a la dirección de la API.

La guía general y la documentación de arquitectura están en ../README.md y ../docs/.
