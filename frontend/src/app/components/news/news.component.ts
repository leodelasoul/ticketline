import {ChangeDetectorRef, Component, OnInit, TemplateRef, ViewChild, ViewChildren} from '@angular/core';
import {NewsService} from '../../services/news.service';
import {News} from '../../dtos/news';
import {NgbModal, NgbPaginationConfig} from '@ng-bootstrap/ng-bootstrap';
import {UntypedFormBuilder, NgForm} from '@angular/forms';
import {AuthService} from '../../services/auth.service';

@Component({
    selector: 'app-news',
    templateUrl: './news.component.html',
    styleUrls: ['./News.component.scss'],
    standalone: false
})
export class NewsComponent implements OnInit {

  error = false;
  errorNews = '';
  // After first submission attempt, form validation will start
  submitted = false;

  currentNews: News;

  private news: News[];

  constructor(private newsService: NewsService,
              private ngbPaginationConfig: NgbPaginationConfig,
              private formBuilder: UntypedFormBuilder,
              private cd: ChangeDetectorRef,
              private authService: AuthService,
              private modalService: NgbModal) {
  }

  ngOnInit() {
    //this.loadNews();
  }

  /**
   * Returns true if the authenticated user is an admin
   */
  isAdmin(): boolean {
    return this.authService.getUserRole() === 'ADMIN';
  }

  openAddModal(newsAddModal: TemplateRef<any>) {
    this.currentNews = new News();
    this.modalService.open(newsAddModal, {ariaLabelledBy: 'modal-basic-title'});
  }

  openExistingNewsModal(id: number, newsAddModal: TemplateRef<any>) {
    // this.newsService.getNewsById(id).subscribe({
    //   next: res => {
    //     this.currentNews = res;
    //     this.modalService.open(newsAddModal, {ariaLabelledBy: 'modal-basic-title'});
    //   },
    //   error: err => {
    //     this.defaultServiceErrorHandling(err);
    //   }
    // });
  }

  /**
   * Starts form validation and builds a News dto for sending a creation request if the form is valid.
   * If the procedure was successful, the form will be cleared.
   */
  addNews(form) {
    this.submitted = true;


    if (form.valid) {
      this.currentNews.publishedAt = new Date().toISOString();
      this.createNews(this.currentNews);
      this.clearForm();
    }
  }

  getNews(): News[] {
    return this.news;
  }

  /**
   * Error flag will be deactivated, which clears the error News
   */
  vanishError() {
    this.error = false;
  }

  /**
   * Sends News creation request
   *
   * @param News the News which should be created
   */
  private createNews(News: News) {
    // this.newsService.createNews(News).subscribe({
    //     next: () => {
    //       this.loadNews();
    //     },
    //     error: error => {
    //       this.defaultServiceErrorHandling(error);
    //     }
    //   }
    // );
  }

  /**
   * Loads the specified page of News from the backend
   */
  private loadNews() {
    // this.newsService.getNews().subscribe({
    //   next: (News: News[]) => {
    //     this.news = News;
    //   },
    //   error: error => {
    //     this.defaultServiceErrorHandling(error);
    //   }
    // });
  }


  private defaultServiceErrorHandling(error: any) {
    console.log(error);
    this.error = true;
    if (typeof error.error === 'object') {
      this.errorNews = error.error.error;
    } else {
      this.errorNews = error.error;
    }
  }

  private clearForm() {
    this.currentNews = new News();
    this.submitted = false;
  }

}
