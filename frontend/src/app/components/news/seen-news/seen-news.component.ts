import { Component, OnInit } from '@angular/core';
import { News, NewsDetailDto, NewsListDto } from '../../../dtos/news';
import { NewsService } from '../../../services/news.service';
import { ToastrService } from 'ngx-toastr';

@Component({
  selector: 'app-seen-news',
  templateUrl: './seen-news.component.html',
  styleUrls: ['./seen-news.component.scss'],
  standalone: false,
})
export class SeenNewsComponent implements OnInit {
  seenNews: NewsDetailDto[] = [];
  loading = true;
  error = false;
  errorNews = '';
  imageUrls = new Map<number, string>();
  layoutRows: { expanded?: NewsDetailDto; items?: NewsDetailDto[] }[] = [];
  selectedNewsDetail: NewsDetailDto | null = null;

  constructor(
    private newsService: NewsService,
    private toastr: ToastrService
  ) {}

  ngOnInit(): void {
    this.newsService.getSeenNews().subscribe({
      next: data => {
        this.seenNews = data;
        this.generateLayout();
        this.loading = false;
      },
      error: () => {
        this.error = true;
        this.errorNews = 'Could not generate Layout';
        this.loading = false;
      },
    });
  }

  getDateOnly(date: string): string {
    return new Date(date).toLocaleDateString();
  }

  vanishError(): void {
    this.error = false;
    this.errorNews = '';
  }

  openExistingNewsModal(newsId: number): void {
    for (const row of this.layoutRows) {
      row.expanded = undefined;

      if (row.items) {
        const found = row.items.find(n => n.id === newsId);
        if (found) {
          if (found.image && !found.image.startsWith('data:image')) {
            found.image = 'data:image/jpeg;base64,' + found.image;
          }

          row.expanded = found;
          console.log('Expanded row set for:', newsId);
        }
      }
    }
  }

  private generateLayout(): void {
    this.layoutRows = [];
    for (let i = 0; i < this.seenNews.length; i += 3) {
      this.layoutRows.push({ items: this.seenNews.slice(i, i + 3) });
    }
  }
}
