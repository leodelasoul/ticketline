import { Component, OnInit } from '@angular/core';
import { NewsService } from '../../../services/news.service';
import { NewsListDto, NewsSearchDto } from '../../../dtos/news';
import { Pagination, PaginatedResponse } from '../../../dtos/pagination';
import { Subject } from 'rxjs';
import { debounceTime } from 'rxjs/operators';
import { ToastrService } from 'ngx-toastr';

@Component({
  selector: 'app-admin-news',
  templateUrl: './admin-news.component.html',
  styleUrls: ['./admin-news.component.scss'],
  standalone: false,
})
export class AdminNewsComponent implements OnInit {
  news: NewsListDto[] = [];
  pagination: Pagination = { page: 1, size: 10, totalItems: 0, totalPages: 0 };
  searchParams: NewsSearchDto = {};
  private searchStream = new Subject<void>();
  selectedNews: NewsListDto | null = null;
  deleteNewsMethod = 'delete';
  error = false;
  errorNews = '';

  constructor(
    private newsService: NewsService,
    private toastr: ToastrService
  ) {}

  ngOnInit() {
    this.loadPage(0);
    this.searchStream.pipe(debounceTime(300)).subscribe(() => this.loadPage(0));
  }

  loadPage(pageIndex: number) {
    this.newsService
      .search(pageIndex, this.pagination.size, this.searchParams)
      .subscribe((resp: PaginatedResponse<NewsListDto>) => {
        this.news = resp.content;
        this.pagination = {
          page: resp.pageable.pageNumber + 1,
          size: resp.pageable.pageSize,
          totalItems: resp.totalElements,
          totalPages: resp.totalPages,
        };
      });
  }

  onPageChange(page: number) {
    this.loadPage(page - 1);
  }

  clearFilter() {
    this.searchParams = {};
    this.searchStream.next();
  }

  searchChanged() {
    this.searchStream.next();
  }

  /** Opens a confirmation dialog and, if confirmed, deletes the news
   * */
  onNewsDeleteConfirm() {
    if (!this.selectedNews) return;
    this.newsService.deleteNews(this.selectedNews.id).subscribe({
      next: () => {
        this.news = this.news.filter(n => n.id !== this.selectedNews?.id);
        this.toastr.success(`News “${this.selectedNews!.title}” deleted.`, 'Deleted', {
          enableHtml: true,
          timeOut: 10000,
        });
        this.selectedNews = null;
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
}
