import { Component, OnInit } from '@angular/core';
import { News, NewsDetailDto, NewsListDto } from '../../../dtos/news';
import { NewsService } from '../../../services/news.service';
import { ToastrService } from 'ngx-toastr';
import { AuthService } from '../../../services/auth.service';
import { Router } from '@angular/router';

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
  layoutRows: { expanded?: NewsDetailDto; items?: NewsDetailDto[] }[] = [];
  imageUrls = new Map<number, string>();

  constructor(
    private newsService: NewsService,
    private toastr: ToastrService,
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.newsService.getSeenNews().subscribe({
      next: data => {
        this.seenNews = data;

        for (const news of this.seenNews) {
          if (news.imageUrl && !this.imageUrls.has(news.id)) {
            this.loadImageUrls(news.id);
          }
        }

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
          row.expanded = found;
          console.log('Expanded row set for:', newsId);
        }
      }
    }
  }

  loadImageUrls(id: number): void {
    this.newsService.getImageById(id).subscribe(blob => {
      if (blob.size === 0) {
        console.warn(`Leerer Blob für News-ID: ${id}`);
        return;
      }
      const objectURL = URL.createObjectURL(blob);
      this.imageUrls.set(id, objectURL);
    });
  }

  private generateLayout(): void {
    this.layoutRows = [];
    for (let i = 0; i < this.seenNews.length; i += 3) {
      this.layoutRows.push({ items: this.seenNews.slice(i, i + 3) });
    }
  }

  getDateOnly(date: string): string {
    if (!date) return '';
    const parts = date.split('T')[0].split('/');
    if (parts.length === 3) {
      const [day, month, year] = parts;
      return new Date(`${year}-${month}-${day}`).toLocaleDateString();
    }
    return new Date(date).toLocaleDateString();
  }

  isAdmin(): boolean {
    return this.authService.getUserRole() === 'ADMIN';
  }

  toggleAdminView(): void {
    if (this.isAdmin()) {
      this.router.navigate(['/news']);
    }
  }
}
