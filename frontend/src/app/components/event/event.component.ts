import { Component, OnInit } from '@angular/core';
import { EventList } from '../../dtos/event';
import { EventService } from '../../services/event.service';
import { NgIf, NgFor } from '@angular/common';

@Component({
  selector: 'app-event',
  imports: [NgIf, NgFor],
  templateUrl: './event.component.html',
  styleUrl: './event.component.scss',
})
export class EventComponent implements OnInit {
  events: EventList[] = [];
  currentPage = 0;
  totalPages = 0;
  size = 10;

  imageUrls: { [key: number]: string } = {};

  constructor(private eventService: EventService) {}

  ngOnInit(): void {
    this.loadEvents(0);
  }

  loadEvents(page: number): void {
    this.eventService.getUpcomingEvents(page, this.size).subscribe(data => {
      this.events = data.content;
      this.currentPage = data.number;
      this.totalPages = data.totalPages;

      for (const event of this.events) {
        this.loadImageUrls(event.id);
      }
    });
  }

  goToPage(page: number): void {
    this.loadEvents(page);
  }

  goToPreviousPage(): void {
    if (this.currentPage > 0) {
      this.goToPage(this.currentPage - 1);
    }
  }

  goToNextPage(): void {
    if (this.currentPage < this.totalPages - 1) {
      this.goToPage(this.currentPage + 1);
    }
  }

  getMiddlePages(): number[] {
    const pages: number[] = [];

    const start = Math.max(1, this.currentPage - 1);
    const end = Math.min(this.totalPages - 2, this.currentPage + 1);

    for (let i = start; i <= end; i++) {
      pages.push(i);
    }

    return pages;
  }

  loadImageUrls(id: number): void {
    this.eventService.getImageById(id).subscribe(data => {
      const url = URL.createObjectURL(data);
      this.imageUrls[id] = url;
    });
  }
}
