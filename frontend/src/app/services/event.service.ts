import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Globals } from '../global/globals';
import { Observable } from 'rxjs';
import { PaginatedResponse } from '../dtos/pagination';
import { EventListDto, EventSearchDto, EventDto } from '../dtos/event';
import { Performance } from '../dtos/performance';

@Injectable({
  providedIn: 'root',
})
export class EventService {
  private NewsBaseUri: string = this.globals.backendUri + '/event';

  constructor(
    private http: HttpClient,
    private globals: Globals
  ) {}

  getUpcomingEvents(page: number, size: number): Observable<PaginatedResponse<EventListDto>> {
    const params = new HttpParams().set('size', size).set('page', page);
    return this.http.get<PaginatedResponse<EventListDto>>(this.NewsBaseUri, { params });
  }

  search(page: number, size: number, searchParams: EventSearchDto): Observable<PaginatedResponse<EventListDto>> {
    let params = new HttpParams().set('size', size).set('page', page);

    if (searchParams.searchTerm) {
      params = params.set('searchTerm', searchParams.searchTerm);
    }
    if (searchParams.type) {
      params = params.set('type', searchParams.type);
    }
    if (searchParams.dateAfter) {
      params = params.set('dateAfter', searchParams.dateAfter);
    }
    if (searchParams.dateBefore) {
      params = params.set('dateBefore', searchParams.dateBefore);
    }
    if (searchParams.priceHigherThan != null) {
      params = params.set('priceHigherThan', searchParams.priceHigherThan);
    }
    if (searchParams.priceLowerThan != null) {
      params = params.set('priceLowerThan', searchParams.priceLowerThan);
    }
    if (searchParams.onlyUpcoming != null) {
      params = params.set('onlyUpcoming', searchParams.onlyUpcoming);
    }
    return this.http.get<PaginatedResponse<EventListDto>>(this.NewsBaseUri + '/search', { params });
  }

  getImageById(id: number): Observable<Blob> {
    return this.http.get(`${this.NewsBaseUri}/${id}/image`, {
      responseType: 'blob' as const,
    });
  }

  getEventPerformances(eventId: number): Observable<Performance[]> {
    return this.http.get<Performance[]>(`${this.NewsBaseUri}/${eventId}/performances`);
  }

  getEventById(id: number): Observable<EventDto> {
    return this.http.get<EventDto>(`${this.NewsBaseUri}/${id}`);
  }
}
