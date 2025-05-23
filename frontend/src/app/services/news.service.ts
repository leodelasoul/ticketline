import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { News, NewsCreateDto } from '../dtos/news';
import { Observable } from 'rxjs';
import { Globals } from '../global/globals';
import { NewsDetail } from '../dtos/news-detail';

@Injectable({
  providedIn: 'root',
})
export class NewsService {
  private NewsBaseUri: string = this.globals.backendUri + '/news';
  private userId = '1';

  constructor(
    private httpClient: HttpClient,
    private globals: Globals
  ) {}

  /**
   * Loads all News from the backend
   */
  getNews(): Observable<News[]> {
    console.log('Load all News');
    // HARDCODED USER ID FOR TESTING PURPOSES
    const params = new HttpParams().set('userId', this.userId);
    return this.httpClient.get<News[]>(this.NewsBaseUri, { params });
  }

  /**
   * Persists News to the backend
   *
   * @param newsCreateDto
   */
  createNews(newsCreateDto: NewsCreateDto, picture?: File): Observable<NewsCreateDto> {
    console.log('Create News with title ' + newsCreateDto.title);
    const formData = new FormData();

    const newsBlob = new Blob([JSON.stringify(newsCreateDto)], {
      type: 'application/json',
    });
    formData.append('news', newsBlob);

    if (picture) {
      formData.append('picture', picture, picture.name);
    }

    return this.httpClient.post<NewsCreateDto>(this.NewsBaseUri, formData);
  }

  /**
   * Loads specific News from the backend
   *
   * @param id of News to load
   */
  getNewsDetail(id: number): Observable<NewsDetail> {
    console.log('Load News details for ' + id);
    // HARDCODED USER ID FOR TESTING PURPOSES
    const params = new HttpParams().set('userId', this.userId);
    return this.httpClient.get<NewsDetail>(`${this.NewsBaseUri}/${id}`, { params });
  }
}
