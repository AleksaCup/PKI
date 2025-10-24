// src/app/models/roles.ts
export type AppRole = 'ROLE_ADMIN' | 'ROLE_CA' | 'ROLE_USER';

export function routeForRole(role: string): string {
  // normalizacija, backend šalje npr. "ROLE_USER"
  const r = (role || '').toUpperCase();
  if (r === 'ROLE_ADMIN') return '/dashboard/admin';
  if (r === 'ROLE_CA')     return '/dashboard/ca';
  return '/dashboard/user'; // default za običnog korisnika
}
