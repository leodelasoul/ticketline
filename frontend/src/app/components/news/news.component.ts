import { ChangeDetectorRef, Component, OnInit, TemplateRef } from '@angular/core';
import { NewsService } from '../../services/news.service';
import { convertFromNewsToCreateDto, News, NewsCreateDto } from '../../dtos/news';
import { NgbModal, NgbPaginationConfig } from '@ng-bootstrap/ng-bootstrap';
import { UntypedFormBuilder } from '@angular/forms';
import { AuthService } from '../../services/auth.service';
import { NewsDetail } from '../../dtos/news-detail';

@Component({
  selector: 'app-news',
  templateUrl: './news.component.html',
  styleUrls: ['./news.component.scss'],
  standalone: false,
})
export class NewsComponent implements OnInit {
  error = false;
  errorNews = '';
  // After the first submission attempt, form validation will start
  submitted = false;

  currentNews: News;

  private news: News[] = [];
  private newsRows: News[][] = [];

  expandedNews: NewsDetail | null = null;

  constructor(
    private newsService: NewsService,
    private ngbPaginationConfig: NgbPaginationConfig,
    private formBuilder: UntypedFormBuilder,
    private cd: ChangeDetectorRef,
    private authService: AuthService,
    private modalService: NgbModal
  ) {}

  ngOnInit() {
    this.loadNews();
  }

  /**
   * Returns true if the authenticated user is an admin
   */
  isAdmin(): boolean {
    return this.authService.getUserRole() === 'ADMIN';
  }

  openAddModal(newsAddModal: TemplateRef<any>) {
    this.currentNews = new News();
    this.modalService.open(newsAddModal, { ariaLabelledBy: 'modal-basic-title' });
  }

  openExistingNewsModal(id: number) {
    const prevId = this.expandedNews?.id;
    this.newsService.getNewsDetail(id).subscribe({
      next: detail => {
        if (prevId != null && prevId !== detail.id) {
          this.news = this.news.filter(news => news.id !== prevId);
        }
        this.expandedNews = detail;
      },
      error: err => this.defaultServiceErrorHandling(err),
    });
  }

  /**
   * Starts form validation and builds a News dto for sending a creation request if the form is valid.
   * If the procedure was successful, the form will be cleared.
   */
  addNews(form) {
    this.submitted = true;

    if (form.valid) {
      this.currentNews.publishDate = new Date().toISOString();
      this.createNews(convertFromNewsToCreateDto(this.currentNews)); //convertFromNewsToCreateDto(this.currentNews)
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
   * @param newsCreateDto the News which should be created
   */
  private createNews(newsCreateDto: NewsCreateDto) {
    this.newsService.createNews(newsCreateDto).subscribe({
      next: () => {
        this.loadNews();
      },
      error: error => {
        this.defaultServiceErrorHandling(error);
      },
    });
  }

  /**
   * Loads the specified page of News from the backend
   */
  private loadNews() {
    this.newsService.getNews().subscribe({
      next: (allNews: News[]) => {
        // sort newest first, then keep only 10
        this.news = allNews
          .filter(news => this.parseDMY(news.publishDate).getTime() >= Date.now())
          .sort((a, b) => {
            const timeA = this.parseDMY(a.publishDate).getTime();
            const timeB = this.parseDMY(b.publishDate).getTime();
            if (timeA !== timeB) {
              return timeA - timeB;
            }
            return a.title.localeCompare(b.title);
          })
          .slice(0, 10);
      },
      error: err => {
        this.error = true;
        this.errorNews = typeof err.error === 'object' ? err.error.error : err.error;
      },
    });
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
  /** Helper to split an array into chunks of `size`. */
  private chunk<T>(arr: T[], size: number): T[][] {
    const chunks: T[][] = [];
    for (let i = 0; i < arr.length; i += size) {
      chunks.push(arr.slice(i, i + size));
    }
    return chunks;
  }

  /**
   * Returns an array of “rows” where each row is either:
   *   • { expanded: NewsDetail } → a full-width expanded card
   *   • { items: News[] } → up to three normal cards
   *
   * The expanded card is injected at floor(originalIndex/3).
   */
  get layoutRows(): Array<{ expanded?: NewsDetail; items?: News[] }> {
    const all = this.news;
    // no expansion → just chunk into normal rows
    if (!this.expandedNews) {
      return this.chunk(all, 3).map(items => ({ items }));
    }

    // remove the expanded item and re-chunk
    const expId = this.expandedNews.id;
    const originalIndex = all.findIndex(n => n.id === expId);
    const plain = all.filter(n => n.id !== expId);
    const chunks = this.chunk(plain, 3);
    const expRow = Math.floor(originalIndex / 3);

    const layout: Array<{ expanded?: NewsDetail; items?: News[] }> = [];
    for (let i = 0; i < chunks.length; i++) {
      if (i === expRow) {
        layout.push({ expanded: this.expandedNews });
      }
      layout.push({ items: chunks[i] });
    }
    return layout;
  }

  public parseDMY(s: string): Date {
    const [datePart, timePart] = s.split('T');
    const [d, m, y] = datePart.split('/').map(Number);
    const [hours, minutes, seconds] = timePart.split(':').map(Number);
    return new Date(y, m - 1, d, hours, minutes, seconds);
  }
}
