import { Component } from '@angular/core';
import { FormsModule, NgForm, NgModel } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { User, UserDetailDto } from 'src/app/dtos/user';
import { UserCreateEditMode } from 'src/app/enums/user.enum';
import { AuthService } from 'src/app/services/auth.service';
import { UserService } from 'src/app/services/user.service';

@Component({
  selector: 'app-user-create-edit',
  templateUrl: './user-create-edit.component.html',
  styleUrl: './user-create-edit.component.scss',
  standalone: false
})
export class UserCreateEditComponent {

  
  mode: UserCreateEditMode = UserCreateEditMode.CREATE;

  user: User = {
    admin: false,
    blocked: false,
    email: "",
    firstName: "",
    lastName: "",
    password: "",
  }

  constructor(
    public authService: AuthService,
    private userService: UserService,
    private router: Router,
    private route: ActivatedRoute,
  ) {}


  get title(): string {
    switch (this.mode) {
      case UserCreateEditMode.CREATE:
        return 'Create User';
      case UserCreateEditMode.EDIT:
        return 'Edit User';
      case UserCreateEditMode.DETAIL:
        return 'User Details';
      case UserCreateEditMode.REGISTER:
        return 'Register';
      default:
        return '';
    }
  }

  get isEditMode(): boolean {
    return this.mode === UserCreateEditMode.EDIT;
  }

  get isRegisterMode(): boolean {
    return this.mode === UserCreateEditMode.REGISTER;
  }

  private loadUserData(): void {
    const userId = this.route.snapshot.params.id;
    this.userService.getById(userId).subscribe((user : UserDetailDto) => {
      this.user = {
        id: user.id,
        admin: user.admin,
        blocked: user.blocked,
        email: user.email,
        firstName: user.firstName,
        lastName: user.lastName,
      };
    })

  }
  public onSubmit(form: NgForm): void {

  }

  public dynamicCssClassesForInput(input: NgModel): any {
    return {
      'is-invalid': !input.valid && !input.pristine,
    };
  }


  ngOnInit(): void {
    this.route.data.subscribe(data => {
      this.mode = data.mode;
      if (this.mode == UserCreateEditMode.EDIT || this.mode == UserCreateEditMode.DETAIL) {
        //this.loadUserData();
      }
    });

  }

}
