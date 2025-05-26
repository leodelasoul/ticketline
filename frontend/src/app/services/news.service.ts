import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { News, NewsCreateDto, NewsListDto, NewsSearchDto } from '../dtos/news';
import { Observable } from 'rxjs';
import { Globals } from '../global/globals';
import { NewsDetail } from '../dtos/news-detail';
import { UserService } from './user.service';
import { filter, take, switchMap } from 'rxjs/operators';
import { PaginatedResponse } from '../dtos/pagination';

@Injectable({
  providedIn: 'root',
})
export class NewsService {
  private NewsBaseUri: string = this.globals.backendUri + '/news';

  constructor(
    private httpClient: HttpClient,
    private globals: Globals,
    private userService: UserService
  ) {}

  /**
   * Loads all News from the backend
   */
  getNews(): Observable<News[]> {
    console.log('Load all News');
    return this.userService.currentUser.pipe(
      filter(u => u !== null),
      take(1),
      switchMap(user => {
        const params = new HttpParams().set('userId', user!.id.toString());
        return this.httpClient.get<News[]>(`${this.NewsBaseUri}`, { params });
      })
    );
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
    return this.userService.currentUser.pipe(
      filter(u => u !== null),
      take(1),
      switchMap(user => {
        const params = new HttpParams().set('userId', user!.id.toString());
        return this.httpClient.get<NewsDetail>(`${this.NewsBaseUri}/${id}`, { params });
      })
    );
  }
  /**
   * Loads the image of a News entity from the backend
   *
   * @param id of the news to load the image of.
   */
  public getNewsImage(id: number): Observable<Blob> {
    const url = `${this.NewsBaseUri}/${id}/image`;
    return this.httpClient.get(url, { responseType: 'blob' });
  }

  /** Deletes a news entity by ID (admin only)
   * @param id of the news to delete
   * */
  deleteNews(id: number): Observable<void> {
    return this.httpClient.delete<void>(`${this.NewsBaseUri}/${id}`);
  }

  /** Load and search through all the news for admin management
   * @param page number of page
   * @param size number of items on a page
   * @param params the search parameters to filter the news
   * */
  search(page: number, size: number, params: NewsSearchDto): Observable<PaginatedResponse<NewsListDto>> {
    let httpParams = new HttpParams().set('page', page.toString()).set('size', size.toString());

    if (params.searchTerm) httpParams = httpParams.set('searchTerm', params.searchTerm);
    if (params.publishDateAfter) httpParams = httpParams.set('publishDateAfter', params.publishDateAfter);
    if (params.expirationDateAfter) httpParams = httpParams.set('expirationDateAfter', params.expirationDateAfter);

    return this.httpClient.get<PaginatedResponse<NewsListDto>>(`${this.NewsBaseUri}/search`, { params: httpParams });
  }
}
