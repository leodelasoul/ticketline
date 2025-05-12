import { Component, OnInit } from '@angular/core';
import { NgForm, NgModel } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { User, UserDetailDto } from 'src/app/dtos/user';
import { UserCreateEditMode } from 'src/app/enums/user.enum';
import { AuthService } from 'src/app/services/auth.service';
import { UserService } from 'src/app/services/user.service';

@Component({
  selector: 'app-user',
  templateUrl: './user.component.html',
  styleUrl: './user.component.scss',
  standalone: false
})
export class UserComponent implements OnInit {
  ngOnInit(): void {
    console.log('Method not implemented.');
  }

}
