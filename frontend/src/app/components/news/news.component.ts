import { ChangeDetectorRef, Component, OnInit, TemplateRef } from '@angular/core';
import { NewsService } from '../../services/news.service';
import { convertFromNewsToCreateDto, News, NewsCreateDto, NewsDetailDto } from '../../dtos/news';
import { NgbModal, NgbPaginationConfig } from '@ng-bootstrap/ng-bootstrap';
import { UntypedFormBuilder } from '@angular/forms';
import { AuthService } from '../../services/auth.service';
import { AfterViewInit } from '@angular/core';

@Component({
  selector: 'app-news',
  templateUrl: './news.component.html',
  styleUrls: ['./news.component.scss'],
  standalone: false,
})
export class NewsComponent implements OnInit, AfterViewInit {
  private newsThreshold = 10;
  error = false;
  errorNews = '';
  submitted = false;
  currentNews: News;
  protected news: News[] = [];
  expandedNews: NewsDetailDto | null = null;
  imageUrls: Map<number, string> = new Map();
  isAdminView = false;
  allNews: News[] = [];
  searchTerm = '';
  seenNews = false;
  previousSeenNews = false;

  selectedNews: News | null = null;
  deleteNewsMethod = 'DELETE';

  constructor(
    private newsService: NewsService,
    private ngbPaginationConfig: NgbPaginationConfig,
    private formBuilder: UntypedFormBuilder,
    private cd: ChangeDetectorRef,
    private authService: AuthService,
    private modalService: NgbModal
  ) {}

  ngOnInit() {
    this.loadHotNews();
  }

  ngAfterViewInit() {
    const dialogEl = document.getElementById('confirm-dialog');
    if (dialogEl) {
      dialogEl.addEventListener('hidden.bs.modal', () => {
        this.selectedNews = null;
      });
    }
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

  /**
   * Loads the detailed view of a news
   * @param id the ID of the news to load
   * @returns the detailed view of the news with the given ID
   */
  openExistingNewsModal(id: number) {
    const prevId = this.expandedNews?.id;
    this.newsService.getNewsDetail(id).subscribe({
      next: detail => {
        const hadUrl = !!detail.image;
        detail.image = undefined;

        if (prevId != null && prevId !== detail.id) {
          this.news = this.news.filter(news => news.id !== prevId);
        }
        this.expandedNews = detail;
        if (hadUrl) {
          this.loadDetailImage(detail.id);
        }
        if (this.news.length < this.newsThreshold) {
          this.loadMoreNews();
        }
      },
      error: err => this.defaultServiceErrorHandling(err),
    });
  }

  /**
   * Error flag will be deactivated, which clears the error News
   */
  vanishError() {
    this.error = false;
  }

  /**
   * Loads 10 News from the backend upon load
   * @return first 10 valid news to be shown
   */
  private loadHotNews() {
    this.newsService.getNews().subscribe({
      next: (allNews: News[]) => {
        this.news = allNews
          .filter(news => this.parseDMY(news.expirationDate).getTime() >= Date.now())
          .sort(this.compareNewsByExpirationAndPublish.bind(this))
          .slice(0, this.newsThreshold);
        for (const n of this.news) {
          if (n.image) {
            this.loadImageUrls(n.id);
          }
        }
      },
      error: err => {
        this.defaultServiceErrorHandling(err);
      },
    });
  }

  private loadSeenNews(): void {
    this.newsService.getSeenNews().subscribe({
      next: seenNews => {
        this.news = seenNews;
        for (const n of seenNews) {
          if (n.image) {
            this.loadImageUrls(n.id);
          }
        }
      },
      error: err => this.defaultServiceErrorHandling(err),
    });
  }
  /** Refreshes the news list by loading more news from the backend.
   * The new news will be added to the existing news list.
   * The new news will be sorted by expiration date and publish date.
   * The new news will be filtered to only include news that are not already in the existing news list.
   * @return updated news list
   * */
  private loadMoreNews() {
    this.newsService.getNews().subscribe({
      next: moreNews => {
        const existing = new Set(this.news.map(n => n.id));
        const candidates = moreNews
          .filter(n => !existing.has(n.id))
          .filter(n => this.parseDMY(n.expirationDate).getTime() >= Date.now())
          .sort(this.compareNewsByExpirationAndPublish.bind(this));

        const needed = this.newsThreshold - this.news.length;
        const newItems = candidates.slice(0, needed);
        this.news = [...this.news, ...newItems];

        for (const n of newItems) {
          if (n.image) {
            this.loadImageUrls(n.id);
          }
        }
      },
      error: err => this.defaultServiceErrorHandling(err),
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
  /** Helper to split an array into chunks of `size`.
   * @param arr the array to split
   * @param size the size of each chunk
   * @returns an array of arrays of size `size` containing the elements of `arr`
   * */
  private chunk<T>(arr: T[], size: number): T[][] {
    const chunks: T[][] = [];
    for (let i = 0; i < arr.length; i += size) {
      chunks.push(arr.slice(i, i + size));
    }
    return chunks;
  }

  /**
   * Returns an array of “rows” where each row is either:
   *   • { expanded: NewsDetailDto } → a full-width expanded card
   *   • { items: News[] } → up to three normal cards
   *
   * The expanded card is injected at floor(originalIndex/3).
   * @return 3 element per row grid view
   */
  get layoutRows(): Array<{ expanded?: NewsDetailDto; items?: News[] }> {
    const all = this.news;
    if (!this.expandedNews) {
      return this.chunk(all, 3).map(items => ({ items }));
    }
    const expId = this.expandedNews.id;
    const originalIndex = all.findIndex(n => n.id === expId);
    const plain = all.filter(n => n.id !== expId);
    const chunks = this.chunk(plain, 3);
    const expRow = Math.floor(originalIndex / 3);
    const layout: Array<{ expanded?: NewsDetailDto; items?: News[] }> = [];
    if (chunks.length === 0) {
      layout.push({ expanded: this.expandedNews });
      return layout;
    }
    for (let i = 0; i < chunks.length; i++) {
      if (i === expRow) {
        layout.push({ expanded: this.expandedNews });
      }
      layout.push({ items: chunks[i] });
    }
    if (expRow >= chunks.length) {
      layout.push({ expanded: this.expandedNews });
    }
    return layout;
  }

  /**
   * Parses a date-time string to a Date object.
   * @param s the date-time string to parse
   * @returns a Date object representing the parsed date-time string
   */
  public parseDMY(s: string): Date {
    const [datePart, timePart] = s.split('T');
    const [d, m, y] = datePart.split('/').map(Number);
    const [hours, minutes, seconds] = timePart.split(':').map(Number);
    return new Date(y, m - 1, d, hours, minutes, seconds);
  }
  /**
   * Compares two news by their expiration date and publish date.
   * If the expiration date is the same, the publish date is used to sort the news.
   * If the publish date and expiration date are the same, the news with the lower ID is used to sort the news.
   *
   * @param a first news to compare
   * @param b second news to compare
   * @returns 0 if the two news are equal, 1 if the 1st is greater than the 2nd, -1 if the 1st is less than the 2nd
   */
  private compareNewsByExpirationAndPublish(a: News, b: News): number {
    const expA = this.parseDMY(a.expirationDate).getTime();
    const expB = this.parseDMY(b.expirationDate).getTime();
    if (expA !== expB) {
      return expA - expB;
    }
    const diffA = Math.abs(this.parseDMY(a.publishDate).getTime() - Date.now());
    const diffB = Math.abs(this.parseDMY(b.publishDate).getTime() - Date.now());
    return diffA - diffB;
  }

  /**
   * Parses the datetime string to a date-only string
   * @param datetime string to parse
   * @returns date-only string
   */
  getDateOnly(datetime: string): string {
    return datetime.split('T')[0];
  }

  /**
   * Fetches the image blob for a given news ID, creates an object-URL, and caches it.
   * @param id the ID of the news to fetch the image for
   * @returns the object-URL of the image, or undefined if the image could not be fetched
   */
  private loadImageUrls(id: number): void {
    this.newsService.getNewsImage(id).subscribe(blob => {
      const url = URL.createObjectURL(blob);
      this.imageUrls.set(id, url);
    });
  }

  /**
   * Fetches the image blob for a given news ID for detailed view, creates an object-URL, and caches it.
   * @param id the ID of the news to fetch the image for
   * @returns the object-URL of the image, or undefined if the image could not be fetched
   */
  private loadDetailImage(id: number): void {
    this.newsService.getNewsImage(id).subscribe(blob => {
      const url = URL.createObjectURL(blob);
      if (this.expandedNews?.id === id) {
        this.expandedNews.image = url;
      }
    });
  }

  /** toggle between user (cards) and admin (table) */
  toggleAdminView(): void {
    if (!this.isAdminView) {
      this.previousSeenNews = this.seenNews;
      this.seenNews = false;
      this.loadAdminNews();
    } else {
      this.seenNews = this.previousSeenNews;
      if (this.seenNews) {
        this.loadSeenNews();
      } else {
        this.loadHotNews();
      }
    }
    this.isAdminView = !this.isAdminView;
  }
  /** load the full list for Admin mode */
  private loadAdminNews(): void {
    this.newsService.getNews().subscribe({
      next: allNews => {
        // sort by id ascending
        allNews.sort((a, b) => a.id - b.id);
        this.allNews = allNews;
        this.applyAdminFilter();
      },
      error: err => this.defaultServiceErrorHandling(err),
    });
  }

  /** apply the text‐search filter (client-side) */
  applyAdminFilter(): void {
    const term = this.searchTerm.trim().toLowerCase();
    if (term) {
      this.news = this.allNews.filter(
        n =>
          n.title.toLowerCase().includes(term) ||
          n.summary.toLowerCase().includes(term) ||
          n.article.toLowerCase().includes(term) ||
          (!!n.event && n.event.name.toLowerCase().includes(term))
      );
    } else {
      // no search → show everything
      this.news = [...this.allNews];
    }
  }

  /** called on each keystroke in the search box */
  searchChanged(): void {
    this.applyAdminFilter();
  }

  /** clear the search box & reset the table */
  clearAdminFilter(): void {
    this.searchTerm = '';
    this.applyAdminFilter();
  }

  toggleSeenNews(): void {
    this.seenNews = !this.seenNews;
    if (this.seenNews) {
      this.loadSeenNews();
    } else {
      this.loadHotNews();
    }
  }
}
