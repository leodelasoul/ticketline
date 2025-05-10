import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { News } from '../dtos/news';
import { Observable } from 'rxjs';
import { Globals } from '../global/globals';

@Injectable({
  providedIn: 'root',
})
export class NewsService {
  private NewsBaseUri: string = this.globals.backendUri + '/news';

  constructor(
    private httpClient: HttpClient,
    private globals: Globals
  ) {}

  /**
   * Loads all Newss from the backend
   */
  getNews(): Observable<News[]> {
    return this.httpClient.get<News[]>(this.NewsBaseUri);
  }

  /**
   * Loads specific News from the backend
   *
   * @param id of News to load
   */
  getNewsById(id: number): Observable<News> {
    console.log('Load News details for ' + id);
    return this.httpClient.get<News>(this.NewsBaseUri + '/' + id);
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
}
