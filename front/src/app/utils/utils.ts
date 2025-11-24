import { UserDTO } from "../dto/user.dto";

export function formatUserLabel(u: UserDTO): string {
  const name = [u.firstName, u.lastName].filter(Boolean).join(' ');
  const base = name || u.email;
  const org  = u.organization ? ` · ${u.organization}` : '';
  const role = u.role === 'ROLE_ADMIN'
    ? 'ADMIN'
    : u.role === 'ROLE_CA'
      ? 'CA'
      : 'USER';

  return `${base}${org} (${role})`;
}
