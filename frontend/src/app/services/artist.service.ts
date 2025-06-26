import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Globals } from '../global/globals';
import { Artist } from '../dtos/artist';

@Injectable({
  providedIn: 'root',
})
export class ArtistService {
  private artistBaseUri: string = this.globals.backendUri + '/artist';

  constructor(
    private httpClient: HttpClient,
    private globals: Globals
  ) {}

  search(searchTerm: string): Observable<Artist[]> {
    const params = new HttpParams().set('searchTerm', searchTerm);
    return this.httpClient.get<Artist[]>(`${this.artistBaseUri}/search`, { params });
  }
}
