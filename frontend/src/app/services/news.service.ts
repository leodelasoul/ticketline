import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { News } from '../dtos/news';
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
   * @param News to persist
   */
  createNews(News: News): Observable<News> {
    console.log('Create News with title ' + News.title);
    return this.httpClient.post<News>(this.NewsBaseUri, News);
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
