import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Globals } from '../global/globals';
import { Observable } from 'rxjs';
import { PaginatedResponse } from '../dtos/pagination';
import { EventListDto, EventSearchDto, TopEventDto, EventDto } from '../dtos/event';
import { Performance } from '../dtos/performance';

@Injectable({
  providedIn: 'root',
})
export class EventService {
  private EventBaseUri: string = this.globals.backendUri + '/event';

  constructor(
    private http: HttpClient,
    private globals: Globals
  ) {}

  getUpcomingEvents(page: number, size: number): Observable<PaginatedResponse<EventListDto>> {
    const params = new HttpParams().set('size', size).set('page', page).set('onlyUpcoming', 'true');
    return this.http.get<PaginatedResponse<EventListDto>>(this.EventBaseUri + '/search', { params });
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
    return this.http.get<PaginatedResponse<EventListDto>>(this.EventBaseUri + '/search', { params });
  }

  getImageById(id: number): Observable<Blob> {
    console.log('Get image for event ' + id);
    return this.http.get(`${this.EventBaseUri}/${id}/image`, {
      responseType: 'blob' as const,
    });
  }

  getTopTenEvents(type: string, month: string): Observable<TopEventDto[]> {
    let params = new HttpParams().set('month', month);

    if (type !== '' && type !== undefined && type !== null) {
      params = params.set('eventType', type);
    }

    return this.http.get<TopEventDto[]>(`${this.EventBaseUri}/top-events`, { params });
  }

  getEventPerformances(eventId: number): Observable<Performance[]> {
    return this.http.get<Performance[]>(`${this.EventBaseUri}/${eventId}/performances`);
  }

  getEventById(id: number): Observable<EventDto> {
    return this.http.get<EventDto>(`${this.EventBaseUri}/${id}`);
  }

  createEvent(form: FormData): Observable<EventDto> {
    return this.http.post<EventDto>(`${this.EventBaseUri}`, form);
  }

  getFilteredEvents(
    page: number,
    size: number,
    searchTerm?: string,
    priceLower?: number,
    priceUpper?: number
  ): Observable<PaginatedResponse<EventListDto>> {
    let params = new HttpParams().set('page', page).set('size', size);

    if (searchTerm) {
      params = params.set('searchTerm', searchTerm);
    }
    if (priceLower != null) {
      params = params.set('priceLower', priceLower);
    }
    if (priceUpper != null) {
      params = params.set('priceUpper', priceUpper);
    }

    return this.http.get<PaginatedResponse<EventListDto>>(this.EventBaseUri + '/filter', { params });
  }

  getPriceRange(): Observable<{ min: number; max: number }> {
    return this.http.get<{ min: number; max: number }>(this.EventBaseUri + '/price-range');
  }
}
