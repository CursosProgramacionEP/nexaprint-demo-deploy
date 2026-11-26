import { LayoutDashboard, Layers, Boxes, ArrowLeftRight, FolderOpen, Printer, Users } from 'lucide-react';
export const navigation = [
  { path: '/dashboard', label: 'Panel general', icon: LayoutDashboard },
  { path: '/produccion', label: 'Cola de producción', clientLabel: 'Mis trabajos', icon: Layers },
  { path: '/inventario', label: 'Inventario', icon: Boxes, roles: ['ADMIN', 'OPERADOR'] },
  { path: '/movimientos', label: 'Movimientos', icon: ArrowLeftRight, roles: ['ADMIN', 'OPERADOR'] },
  { path: '/archivos', label: 'Archivos y revisión', clientLabel: 'Mis archivos', icon: FolderOpen },
  { path: '/impresoras', label: 'Impresoras', icon: Printer, roles: ['ADMIN', 'OPERADOR'] },
  { path: '/usuarios', label: 'Usuarios', icon: Users, roles: ['ADMIN'] },
];

