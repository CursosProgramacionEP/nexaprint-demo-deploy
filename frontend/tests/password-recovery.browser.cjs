// Flujo por enlace con API controlada: no envía correos ni modifica una base real.
const { chromium } = require(process.env.PLAYWRIGHT_MODULE || 'playwright');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const BASE = process.env.FRONTEND_URL || 'http://127.0.0.1:5173';
const token = 'a'.repeat(43), expired = 'b'.repeat(43);
fs.mkdirSync('.qa/ronda4', { recursive: true });

(async () => {
  const browser = await chromium.launch({ channel: 'msedge', headless: true });
  try {
    const context = await browser.newContext({ viewport: { width: 1440, height: 1000 } });
    await context.addInitScript(() => localStorage.setItem('nexaprint_theme', 'light'));
    const page = await context.newPage(), errors = [], writes = [];
    let requestFailure = true, resetFailure = true;
    page.on('pageerror', error => errors.push(error.message));
    await page.route('**/api/**', async route => {
      const req = route.request(), path = new URL(req.url()).pathname, body = req.postDataJSON();
      assert.equal(req.headers().authorization, undefined);
      writes.push({ path, body });
      const reply = (mensaje, status = 200) => route.fulfill({ status, contentType: 'application/json', body: JSON.stringify({ mensaje }) });
      if (path.endsWith('/password/request')) {
        assert.equal(body.email, 'juan@test.com');
        return reply(requestFailure ? 'La recuperación por correo aún no está configurada.' : 'Si la cuenta existe, recibirá instrucciones.', requestFailure ? 503 : 200);
      }
      if (path.endsWith('/password/validate')) {
        assert.ok([token, expired].includes(body.token));
        return reply(body.token === expired ? 'El enlace es inválido, ha vencido o ya fue utilizado. Solicite uno nuevo.' : 'Enlace válido.', body.token === expired ? 400 : 200);
      }
      if (path.endsWith('/password/reset')) {
        assert.deepEqual(body, { token, password: 'MiNuevaClave2026!' });
        return reply(resetFailure ? 'El enlace es inválido, ha vencido o ya fue utilizado. Solicite uno nuevo.' : 'Contraseña actualizada.', resetFailure ? 400 : 200);
      }
      throw new Error('API inesperada: ' + path);
    });
    await page.goto(BASE + '/login');
    await page.getByRole('heading', { name: 'Lleva tus proyectos al siguiente nivel.' }).waitFor();
    assert.equal(await page.getByText(/Ejemplo:.*Clave/).count(), 0);
    assert.equal(await page.locator('input[placeholder]').count(), 0);
    await page.screenshot({ path: '.qa/ronda4/login-claro.png', fullPage: true });
    await page.getByRole('button', { name: 'Cambiar tema' }).click();
    await page.waitForTimeout(200);
    await page.screenshot({ path: '.qa/ronda4/login-oscuro.png', fullPage: true });
    await page.getByRole('button', { name: 'Cambiar tema' }).click();
    await page.getByRole('link', { name: '¿Olvidaste tu contraseña?' }).click();
    await page.getByRole('heading', { name: 'Ingrese correo electrónico' }).waitFor();
    await page.screenshot({ path: '.qa/ronda4/ingresar-correo.png', fullPage: true });
    await page.getByLabel('Correo electrónico').fill('juan@test.com');
    await page.getByRole('button', { name: 'Enviar instrucciones' }).click();
    await page.getByText('La recuperación por correo aún no está configurada.', { exact: true }).waitFor();
    requestFailure = false;
    await page.getByRole('button', { name: 'Enviar instrucciones' }).click();
    await page.getByText(/Si el correo pertenece a una cuenta activa/).waitFor();
    assert.equal(await page.getByRole('button', { name: /Reenviar en/ }).isDisabled(), true);
    assert.equal(await page.getByLabel('Código de seguridad').count(), 0);
    const email = fs.readFileSync('../backend/src/main/resources/mail/password-reset.html', 'utf8')
      .replaceAll('{{RESET_URL}}', BASE + '/restablecer-contrasena#token=' + token);
    await page.setContent(email);
    await page.screenshot({ path: '.qa/ronda4/correo-recuperacion.png', fullPage: true });
    await page.getByRole('link', { name: 'ACTUALIZAR CONTRASEÑA' }).click();
    await page.getByRole('heading', { name: 'Cambiar contraseña' }).waitFor();
    await page.locator('input[name=password]').waitFor();
    assert.equal(new URL(page.url()).hash, '');
    assert.equal(await page.locator('input[name=password]').inputValue(), '');
    assert.equal(await page.locator('input[name=confirmation]').inputValue(), '');
    assert.equal(await page.getByText(/Ejemplo:/).count(), 0);
    await page.screenshot({ path: '.qa/ronda4/cambiar-contrasena.png', fullPage: true });
    await page.getByRole('button', { name: 'Cambiar tema' }).click();
    await page.waitForTimeout(200);
    await page.screenshot({ path: '.qa/ronda4/cambiar-contrasena-oscuro.png', fullPage: true });
    await page.getByRole('button', { name: 'Cambiar tema' }).click();
    await page.getByRole('button', { name: 'Mostrar nueva contraseña', exact: true }).click();
    assert.equal(await page.locator('input[name=password]').getAttribute('type'), 'text');
    assert.equal(await page.getByText(/Ejemplo:/).count(), 0);
    await page.getByRole('button', { name: 'Ocultar nueva contraseña', exact: true }).click();
    await page.locator('input[name=password]').fill('MiNuevaClave2026!');
    await page.locator('input[name=confirmation]').fill('NoCoincide2026!');
    const count = writes.length;
    await page.getByRole('button', { name: 'Restaurar contraseña' }).click();
    await page.getByText('Las contraseñas no coinciden.', { exact: true }).waitFor();
    assert.equal(writes.length, count);
    await page.locator('input[name=confirmation]').fill('MiNuevaClave2026!');
    await page.getByRole('button', { name: 'Restaurar contraseña' }).click();
    await page.getByText(/El enlace es inválido/).waitFor();
    resetFailure = false;
    await page.getByRole('button', { name: 'Restaurar contraseña' }).click();
    await page.waitForURL('**/login');
    await page.getByText('Su contraseña se actualizó correctamente. Inicie sesión con su nueva contraseña.', { exact: true }).waitFor();
    await page.screenshot({ path: '.qa/ronda4/login-actualizado.png', fullPage: true });
    await page.goto(BASE + '/restablecer-contrasena#token=' + expired);
    await page.getByRole('link', { name: 'Solicitar nuevo enlace' }).waitFor();
    assert.equal(await page.locator('input[name=password]').count(), 0);
    await page.goto(BASE + '/restablecer-contrasena');
    await page.getByText('El enlace está incompleto. Solicite uno nuevo.', { exact: true }).waitFor();
    await page.goto(BASE + '/register');
    await page.locator('input[name=password]').waitFor();
    assert.equal(await page.getByText(/Ejemplo:.*Clave/).count(), 0);
    await page.getByRole('button', { name: 'Mostrar contraseña', exact: true }).click();
    assert.equal(await page.getByText(/Ejemplo:.*Clave/).count(), 0);
    for (const path of ['/login', '/register', '/recuperar-acceso', '/restablecer-contrasena#token=' + token]) {
      await page.goto(BASE + path);
      await page.setViewportSize({ width: 390, height: 844 });
      if (path.includes('#')) await page.locator('input[name=password]').waitFor();
      assert.ok(await page.evaluate(() => document.documentElement.scrollWidth <= innerWidth + 1), 'Desborde móvil ' + path);
    }
    assert.deepEqual(errors, []);
    console.log(JSON.stringify({ passed: 'Login, correo, enlace, caducidad, campos sensibles, cambio de contraseña, regreso al login y móvil', requests: writes.length, errors }, null, 2));
  } finally { await browser.close(); }
})().catch(error => { console.error(error); process.exit(1); });
