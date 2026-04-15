export interface LoginRequest {
  username: string;
  password: string;
}

export interface AuthTokenResponse {
  userId: number;
  username: string;
  token: string;
  expiresAt: string;
}

export interface CurrentUser {
  userId: number;
  username: string;
  createdTime?: string;
}

