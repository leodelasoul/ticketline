import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Venue } from '../dtos/venue';
import { Stage } from '../dtos/stage';
import { Globals } from '../global/globals';

@Injectable({
  providedIn: 'root',
})
export class VenueService {
  private venueBaseUri: string = this.globals.backendUri + '/venue';

  constructor(
    private httpClient: HttpClient,
    private globals: Globals
  ) {}

  /**
   * Loads all venues from the backend
   */
  getVenues(): Observable<Venue[]> {
    console.log('Load all venues');
    return this.httpClient.get<Venue[]>(this.venueBaseUri);
  }

  /**
   * Loads specific venue from the backend
   *
   * @param id of venue to load
   */
  getVenueDetail(id: number): Observable<Venue> {
    console.log('Load venue details for ' + id);
    return this.httpClient.get<Venue>(`${this.venueBaseUri}/${id}`);
  }

  /**
   * Loads stages for a specific venue from the backend
   *
   * @param id of venue to load stages for
   */
  getVenueStages(id: number): Observable<Stage[]> {
    console.log('Load stages for venue ' + id);
    return this.httpClient.get<Stage[]>(`${this.venueBaseUri}/${id}/stages`);
  }

  /**
   * Gets a venue by its ID
   * @param id the ID of the venue to get
   * @returns an observable of the venue
   */
  getVenueById(id: number): Observable<Venue> {
    return this.httpClient.get<Venue>(`${this.venueBaseUri}/${id}`);
  }

  /**
   * Updates a venue
   * @param venue the venue to update
   * @returns an observable of the updated venue
   */
  updateVenue(venue: Venue): Observable<Venue> {
    return this.httpClient.put<Venue>(`${this.venueBaseUri}/${venue.id}`, venue);
  }

  search(searchTerm: string): Observable<Venue[]> {
    const params = new HttpParams().set('searchTerm', searchTerm);
    return this.httpClient.get<Venue[]>(`${this.venueBaseUri}/search`, { params });
  }

  createVenue(venue: Venue): Observable<Venue> {
    return this.httpClient.post<Venue>(this.venueBaseUri, venue);
  }
}
