export interface User {
  id?: number;
  admin: boolean;
  blocked: boolean;
  email: string;
  firstName: string;
  lastName: string;
  password?: string;
}

export interface UserListDto {
  id: number;
  fullName: string;
  email: string;
  blocked: boolean;
  admin: boolean;
}

export interface UserCreateDto {
  admin: boolean;
  blocked: boolean;
  email: string;
  firstName: string;
  lastName: string;
  password: string;
}

export interface UserVerificationDto {
  email: string;
  firstName: string;
  lastName: string;
  verificationCode: string;
}

export interface UserDetailDto {
  id: number;
  admin: boolean;
  blocked: boolean;
  email: string;
  firstName: string;
  lastName: string;
}

export interface UserUpdateDto extends UserDetailDto {
  password: string;
}
