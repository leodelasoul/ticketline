import { Component, Input } from '@angular/core';
import { NewsDetail } from '../../../dtos/news-detail';

@Component({
  selector: 'app-news-detail',
  templateUrl: './news-detail.component.html',
  styleUrls: ['./news-detail.component.scss'],
  standalone: false,
})
export class NewsDetailComponent {
  @Input() newsDetail!: NewsDetail;
}
