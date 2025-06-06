import { Component, Input } from '@angular/core';
import { NewsDetailDto } from '../../../dtos/news';

@Component({
  selector: 'app-news-detail',
  templateUrl: './news-detail.component.html',
  styleUrls: ['./news-detail.component.scss'],
  standalone: false,
})
export class NewsDetailComponent {
  @Input() newsDetail!: NewsDetailDto;
  @Input() imageUrl?: string;
  /**
   * Parses the datetime string to a date-only string
   * @param datetime string to parse
   * @returns date-only string
   */
  getDateOnly(datetime: string): string {
    return datetime.split('T')[0];
  }
}
