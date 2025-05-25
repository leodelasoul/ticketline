import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-pagination',
  standalone: true,
  imports: [CommonModule],
  template: `
    <nav class="d-flex justify-content-center mt-2" *ngIf="totalItems > 0">
      <ul class="pagination custom-pagination">
        <!-- Previous Button -->
        <li class="page-item me-4" [class.disabled]="currentPage === 1">
          <button class="page-link btn btn-lg" (click)="onPreviousPage()">←</button>
        </li>

        <!-- Page Numbers -->
        <ng-container *ngFor="let page of pages">
          <li *ngIf="page > 0" class="page-item" [class.active]="page === currentPage">
            <button class="page-link btn btn-lg" (click)="onPageChange(page)">{{ page }}</button>
          </li>
          <li *ngIf="page < 0" class="page-item disabled">
            <span class="page-link">...</span>
          </li>
        </ng-container>

        <!-- Next Button -->
        <li class="page-item ms-4" [class.disabled]="currentPage === totalPages">
          <button class="page-link btn btn-lg" (click)="onNextPage()">→</button>
        </li>
      </ul>
    </nav>
  `,
})
export class PaginationComponent {
  @Input() currentPage = 1;
  @Input() totalPages = 1;
  @Input() totalItems = 0;
  @Output() pageChange = new EventEmitter<number>();

  get pages(): number[] {
    const result: number[] = [];
    const maxPagesToShow = 5;

    if (this.totalPages <= maxPagesToShow) {
      // If we have fewer pages than the max to show, display all pages
      for (let i = 1; i <= this.totalPages; i++) {
        result.push(i);
      }
    } else {
      // Always include page 1
      result.push(1);

      // Calculate the range of pages to show around the current page
      const leftOffset = Math.floor((maxPagesToShow - 3) / 2); // -3 for first, last, and current
      const rightOffset = Math.ceil((maxPagesToShow - 3) / 2);

      let startPage = Math.max(2, this.currentPage - leftOffset);
      let endPage = Math.min(this.totalPages - 1, this.currentPage + rightOffset);

      // Adjust if we're near the beginning
      if (startPage <= 2) {
        startPage = 2;
        endPage = Math.min(this.totalPages - 1, startPage + maxPagesToShow - 3);
      }

      // Adjust if we're near the end
      if (endPage >= this.totalPages - 1) {
        endPage = this.totalPages - 1;
        startPage = Math.max(2, endPage - (maxPagesToShow - 3));
      }

      // Add ellipsis after page 1 if needed
      if (startPage > 2) {
        result.push(-1); // -1 represents ellipsis
      }

      // Add the middle pages
      for (let i = startPage; i <= endPage; i++) {
        result.push(i);
      }

      // Add ellipsis before the last page if needed
      if (endPage < this.totalPages - 1) {
        result.push(-2); // -2 represents ellipsis
      }

      // Always include the last page
      if (this.totalPages > 1) {
        result.push(this.totalPages);
      }
    }

    return result;
  }

  onPageChange(page: number): void {
    if (page !== this.currentPage) {
      this.pageChange.emit(page);
    }
  }

  onPreviousPage(): void {
    if (this.currentPage > 1) {
      this.pageChange.emit(this.currentPage - 1);
    }
  }

  onNextPage(): void {
    if (this.currentPage < this.totalPages) {
      this.pageChange.emit(this.currentPage + 1);
    }
  }
}
