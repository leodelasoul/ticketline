import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SeenNewsComponent } from './seen-news.component';

describe('SeenNewsComponent', () => {
  let component: SeenNewsComponent;
  let fixture: ComponentFixture<SeenNewsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SeenNewsComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(SeenNewsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
