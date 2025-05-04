import {NgModule} from '@angular/core';
import {mapToCanActivate, RouterModule, Routes} from '@angular/router';
import {HomeComponent} from './components/home/home.component';
import {LoginComponent} from './components/login/login.component';
import {AuthGuard} from './guards/auth.guard';
import {NewsComponent} from './components/news/news.component';

const routes: Routes = [
  {path: '', canActivate: mapToCanActivate([AuthGuard]), component: HomeComponent},
  {path: 'login', component: LoginComponent},
  {path: 'news', canActivate: mapToCanActivate([AuthGuard]), component: NewsComponent}
];

@NgModule({
  imports: [RouterModule.forRoot(routes, {useHash: true})],
  exports: [RouterModule]
})
export class AppRoutingModule {
}
