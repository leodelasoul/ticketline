import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Globals } from '../global/globals';
import { PaginatedResponse } from '../dtos/pagination';
import { Observable } from 'rxjs';
import { ReservationGroupDto } from '../dtos/reservation';

@Injectable({
  providedIn: 'root',
})
export class ReservationService {
  private ReservationBaseUri: string = this.globals.backendUri + '/reservation/';

  constructor(
    private http: HttpClient,
    private globals: Globals
  ) {}

  getUserOrders(page: number, size: number): Observable<PaginatedResponse<ReservationGroupDto>> {
    const params = new HttpParams().set('size', size).set('page', page);
    return this.http.get<PaginatedResponse<ReservationGroupDto>>(
      this.ReservationBaseUri + 'getUsersReservationGroups',
      { params }
    );
  }
}
