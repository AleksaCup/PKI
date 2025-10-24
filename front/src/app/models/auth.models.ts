// src/app/models/auth.models.ts
export interface UserInfo {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  role: string;
  organization: string | null;
}

export interface LoginResponse {
  accessToken: string;
  accessTokenExpiresAt: string;   // ISO string
  refreshToken: string;
  refreshTokenExpiresAt: string;  // ISO string
  user: Record<string, any> | UserInfo;
}
