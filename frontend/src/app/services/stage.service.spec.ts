import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { StageService } from './stage.service';
import { Stage, StageWithSectorsAndSeats } from '../dtos/stage';
import { Globals } from '../global/globals';

describe('StageService', () => {
  let service: StageService;
  let httpMock: HttpTestingController;
  let globals: Globals;
  let baseUri: string;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [StageService, Globals],
    });
    service = TestBed.inject(StageService);
    httpMock = TestBed.inject(HttpTestingController);
    globals = TestBed.inject(Globals);
    baseUri = globals.backendUri + '/stage';
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should get a stage with sectors and seats', () => {
    const mockStageWithSectorsAndSeats: StageWithSectorsAndSeats = {
      id: 1,
      name: 'Stage 1',
      venueId: 1,
      venueName: 'Venue 1',
      sectors: [],
    };

    service.getStageWithSectorsAndSeats(1).subscribe(stage => {
      expect(stage).toEqual(mockStageWithSectorsAndSeats);
    });

    const req = httpMock.expectOne(`${baseUri}/1/with-sectors-and-seats`);
    expect(req.request.method).toBe('GET');
    req.flush(mockStageWithSectorsAndSeats);
  });
});
