// Prueba de interfaz con respuestas de API controladas; no usa el backend real.
const BASE=process.env.FRONTEND_URL || 'http://127.0.0.1:5173';
require('node:fs').mkdirSync('.qa',{recursive:true});
const {chromium}=require(process.env.PLAYWRIGHT_MODULE || 'playwright');
const assert=require('node:assert/strict');
const users=[{id:1,rol:'ADMIN',nombreCompleto:'Admin Demo',email:'admin@nexaprint.test',activo:true},{id:2,rol:'OPERADOR',nombreCompleto:'Alex Operador',email:'operador@nexaprint.test',activo:true},{id:3,rol:'CLIENTE',nombreCompleto:'María Cliente',email:'cliente@nexaprint.test',activo:true}];
let supplies=[{id:1,nombre:'Filamento PLA blanco',categoria:'FILAMENTO',unidadMedida:'GRAMOS',stockActual:120,stockMinimo:200,capacidadMaxima:2000,estado:'STOCK_BAJO'}];
let files=[{id:1,usuarioId:3,nombreUsuario:'María Cliente',nombreArchivo:'Carcasa sensor.stl',tipoArchivo:'MODELO_3D',estadoRevision:'PENDIENTE',fechaCarga:'2026-09-26T09:00:00'}];
let printers=[{id:1,nombre:'Ender 3 Pro',modelo:'Creality',tipo:'FDM',estado:'DISPONIBLE'}];
let jobs=[{id:1,titulo:'Carcasa para sensor',clienteId:3,nombreCliente:'María Cliente',operadorId:2,nombreOperador:'Alex Operador',impresoraId:1,nombreImpresora:'Ender 3 Pro',archivoId:1,nombreArchivo:'Carcasa sensor.stl',estado:'PENDIENTE',fechaCreacion:'2026-09-26T09:10:00'}];
const writes=[],errors=[],checks=[];
(async()=>{const browser=await chromium.launch({...(process.env.BROWSER_EXECUTABLE ? {executablePath:process.env.BROWSER_EXECUTABLE} : {channel:'msedge'}),headless:true});
try{for(const user of users){
 const context=await browser.newContext({viewport:{width:1440,height:1000}}),page=await context.newPage();const reads=[];let expired=false;
 page.on('pageerror',e=>errors.push(e.message));
 await page.route('**/api/**',async route=>{
  const req=route.request(),path=new URL(req.url()).pathname.replace('/api',''),method=req.method();let body={};try{body=req.postDataJSON()||{}}catch{}
  const reply=(data,status=200)=>route.fulfill({status,contentType:'application/json',body:JSON.stringify(data)});
  if(expired)return reply({mensaje:'Sesión expirada'},401);
  if(path==='/auth/login'){assert.equal(body.email,user.email);return reply({token:'real-contract-test',rol:user.rol})}
  assert.equal(req.headers().authorization,'Bearer real-contract-test');
  if(method==='GET'){
   reads.push(path);
   if(path==='/usuarios/me')return reply(user);
   if(path==='/usuarios')return reply(users);
   if(path==='/usuarios/operadores')return reply([users[1]]);
   if(path==='/insumos')return reply(supplies);
   if(path==='/insumos/alertas')return reply(supplies);
   if(path==='/insumos/movimientos')return reply([]);
   if(path==='/archivos')return reply(files);
   if(path==='/impresoras')return reply(printers);
   if(path==='/trabajos')return reply(jobs);
   if(path.endsWith('/descarga'))return route.fulfill({body:'solid test\nendsolid test',contentType:'application/octet-stream'});
  }else{
   writes.push({role:user.rol,path,method,body});
   if(path==='/insumos'&&method==='POST'){supplies.push({id:2,...body,estado:'DISPONIBLE'});return reply(supplies[1],201)}
   if(path.endsWith('/movimientos')){assert.equal(body.cantidad,-10);return reply({})}
   if(path.endsWith('/revision')){files[0]={...files[0],...body};return reply(files[0])}
   if(path==='/trabajos'&&method==='POST'){assert.equal(body.archivoId,1);assert.ok(!('clienteId' in body));return reply({id:2,...body},201)}
   if(path.endsWith('/estado')){jobs[0]={...jobs[0],...body};return reply(jobs[0])}
   if(path.endsWith('/operador')){assert.equal(body.operadorId,2);return reply(jobs[0])}
   if(path.endsWith('/impresora')){assert.equal(body.impresoraId,1);return reply(jobs[0])}
   if(path==='/archivos'&&method==='POST'){assert.match(req.postData(),/name="archivo"/);return reply(files[0],201)}
  }
  throw new Error('Unhandled '+method+' '+path);
 });
 await page.goto(BASE+'/login');
 await page.getByLabel('Correo electrónico',{exact:false}).fill(user.email);
 await page.locator('input[name=password]').fill('Password2026!');
 await page.getByRole('button',{name:'Iniciar sesión',exact:true}).click();
 await page.waitForURL('**/dashboard');await page.getByText('Carcasa para sensor',{exact:true}).first().waitFor();
 if(user.rol==='ADMIN'){
  await page.screenshot({path:'.qa/dashboard-check.png',fullPage:true});
  await page.goto(BASE+'/inventario');await page.getByRole('button',{name:'Nuevo insumo',exact:true}).click();
  await page.getByLabel('Nombre del insumo').fill('Resina gris');await page.getByLabel('Capacidad máxima').fill('1000');
  await page.getByLabel('Stock actual').fill('500');await page.getByLabel('Stock mínimo').fill('100');
  await page.getByRole('button',{name:'Guardar cambios'}).click();await page.getByRole('heading',{name:'Resina gris'}).waitFor();
  await page.goto(BASE+'/produccion');
  await page.getByRole('button',{name:'Asignar operador',exact:true}).click();await page.getByLabel('Operador responsable').selectOption('2');
  await page.getByRole('button',{name:'Guardar asignación'}).click();await page.locator('dialog').waitFor({state:'detached'});
  await page.getByRole('button',{name:'Asignar impresora',exact:true}).click();await page.getByLabel('Impresora disponible').selectOption('1');
  await page.getByRole('button',{name:'Guardar asignación'}).click();await page.locator('dialog').waitFor({state:'detached'});
 }
 if(user.rol==='OPERADOR'){
  assert.equal(await page.getByRole('link',{name:'Usuarios',exact:true}).count(),0);
  await page.goto(BASE+'/inventario');await page.getByRole('heading',{name:'Inventario',exact:true}).waitFor();
  assert.equal(await page.getByRole('button',{name:'Nuevo insumo',exact:true}).count(),0);
  await page.getByRole('button',{name:'Movimiento',exact:true}).first().click();
  await page.getByLabel('Tipo de movimiento').selectOption('SALIDA');await page.getByLabel('Cantidad',{exact:false}).fill('10');await page.getByLabel('Motivo').fill('Material para impresión');
  await page.getByRole('button',{name:'Registrar movimiento',exact:true}).click();await page.locator('dialog').waitFor({state:'detached'});
  await page.goto(BASE+'/produccion');await page.getByRole('button',{name:'Iniciar',exact:true}).click();
  await page.getByRole('button',{name:'Iniciar trabajo',exact:true}).click();await page.locator('dialog').waitFor({state:'detached'});
  await page.getByRole('button',{name:'Pausar',exact:true}).click();await page.getByLabel('Motivo de la pausa o fallo').fill('Atasco del filamento');
  await page.getByRole('button',{name:'Pausar trabajo'}).click();await page.locator('dialog').waitFor({state:'detached'});
  await page.getByRole('button',{name:'Reanudar',exact:true}).click();await page.getByRole('button',{name:'Iniciar trabajo',exact:true}).click();await page.locator('dialog').waitFor({state:'detached'});
  await page.getByRole('button',{name:'Finalizar',exact:true}).click();await page.getByRole('button',{name:'Finalizar trabajo',exact:true}).click();await page.locator('dialog').waitFor({state:'detached'});
 }
 await page.goto(BASE+'/archivos');await page.getByRole('heading',{name:'Carcasa sensor.stl'}).waitFor();
 if(user.rol!=='CLIENTE'){
  await page.getByRole('button',{name:'Revisar Carcasa sensor.stl'}).click();await page.getByLabel('Resultado').selectOption('APROBADO');
  await page.getByLabel('Observaciones técnicas').fill('Geometría revisada');await page.getByRole('button',{name:'Guardar revisión'}).click();await page.locator('dialog').waitFor({state:'detached'});
 }else{
  assert.equal(await page.getByRole('button',{name:'Revisar Carcasa sensor.stl'}).count(),0);
  await page.getByRole('button',{name:'Subir archivo',exact:true}).click();await page.getByLabel('Seleccionar archivo').setInputFiles({name:'prueba.stl',mimeType:'application/octet-stream',buffer:Buffer.from('solid test\nendsolid test')});
  await page.getByRole('dialog').getByRole('button',{name:'Subir archivo',exact:true}).click();await page.locator('dialog').waitFor({state:'detached'});
  await page.goto(BASE+'/produccion');await page.getByRole('button',{name:'Nueva solicitud',exact:true}).click();
  await page.getByLabel('Título del trabajo').fill('Mi nueva pieza');await page.getByLabel('Archivo del proyecto').selectOption('1');
  await page.getByRole('button',{name:'Crear solicitud'}).click();await page.locator('dialog').waitFor({state:'detached'});
  assert.equal(await page.getByRole('button',{name:/Eliminar|Asignar operador|Iniciar$/}).count(),0);
  await page.goto(BASE+'/usuarios');await page.getByRole('heading',{name:'Este espacio no está disponible para tu rol'}).waitFor();
  assert.ok(!reads.some(p=>p==='/usuarios'||p.startsWith('/insumos')||p==='/impresoras'));
 }
 for(const url of ['/dashboard','/archivos','/produccion',...(user.rol!=='CLIENTE'?['/inventario','/movimientos','/impresoras']:[]),...(user.rol==='ADMIN'?['/usuarios']:[])]){
  await page.goto(BASE+''+url);await page.locator('main h1').waitFor();await page.setViewportSize({width:390,height:844});
  await page.waitForTimeout(250);assert.ok(await page.evaluate(()=>document.documentElement.scrollWidth<=innerWidth+1),'Mobile overflow '+url);
  if(url==='/dashboard'&&user.rol==='CLIENTE')await page.screenshot({path:'.qa/mobile-check.png',fullPage:true});
  await page.setViewportSize({width:1440,height:1000});
 }
 await page.getByRole('button',{name:'Cambiar tema'}).click();assert.equal(await page.locator('html').getAttribute('data-theme'),'light');
 await page.waitForTimeout(250);if(user.rol==='ADMIN')await page.screenshot({path:'.qa/light-check.png',fullPage:true});
 expired=true;await page.goto(BASE+'/dashboard');await page.waitForURL('**/login');
 checks.push(user.rol+' login, páginas, formularios, móvil, tema y sesión OK');await context.close();
}
assert.deepEqual(errors,[]);console.log(JSON.stringify({checks,writes:writes.map(x=>x.role+' '+x.method+' '+x.path),errors},null,2));
}finally{await browser.close()}})().catch(e=>{console.error(e);process.exit(1)});
