import { E } from '@angular/animations/animation_player.d-D5d9jwCX';

export interface User {
  id?: number;
  admin: boolean;
  blocked: boolean;
  email: string;
  firstName: string;
  lastName: string;
  password?: string;
  dateOfBirth: Date;
}

export interface UserListDto {
  id: number;
  fullName: string;
  email: string;
  dateOfBirth: string;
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

export interface UserRegisterResponseDto {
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
  password?: string;
}
