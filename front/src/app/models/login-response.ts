import { UserInfo } from "./user-info";

export interface LoginResponse {
  accessToken: string;
  accessTokenExpiresAt: string;   // ISO string
  refreshToken: string;
  refreshTokenExpiresAt: string;  // ISO string
  user: Record<string, any> | UserInfo;
}