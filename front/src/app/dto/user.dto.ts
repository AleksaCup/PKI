export interface UserDTO {
  id: number;
  email: string;
  firstName: string | null;
  lastName: string | null;
  organization: string | null;
  role: 'ROLE_ADMIN' | 'ROLE_CA' | 'ROLE_USER';
  enabled: boolean;
  createdAt: string;
}