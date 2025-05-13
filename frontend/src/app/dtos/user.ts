export interface User {
  id?: number;
  admin: boolean;
  blocked: boolean;
  email: string;
  firstName: string;
  lastName: string;
  password?: string;
  dateOfBirth: string;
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
  password?: string;
  dateOfBirth: string;
}

export interface UserRegisterDto {
  email: string;
  firstName: string;
  lastName: string;
  verificationCode: string;
  password: string;
}

export interface UserDetailDto {
  id: number;
  admin: boolean;
  blocked: boolean;
  email: string;
  firstName: string;
  lastName: string;
  dateOfBirth: string;
}

export interface UserUpdateDto extends UserDetailDto {
  password: string;
}
