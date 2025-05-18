import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Globals } from '../global/globals';
import { Observable } from 'rxjs';
import { EventList } from '../dtos/event';
import { Page } from '../dtos/page';

@Injectable({
  providedIn: 'root'
})
export class EventService {
  private NewsBaseUri: string = this.globals.backendUri + '/event'

  constructor(
    private http: HttpClient,
    private globals: Globals
  )   {
  }

  getUpcomingEvents(page: number, size: number): Observable<Page<EventList>> {
    console.log('Load Events details page: ' + page + ' size: ' + size );
    let params = new HttpParams()
      .set('size', size)
      .set('page', page);
    return this.http.get<Page<EventList>>(this.NewsBaseUri, { params });
  }

  getImageById(id: number): Observable<Blob> {
    return this.http.get(`${this.NewsBaseUri}/${id}/image`, {
      responseType: 'blob' as const
    });
  }
}
