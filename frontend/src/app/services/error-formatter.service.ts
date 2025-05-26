import { Injectable, SecurityContext } from '@angular/core';
import { DomSanitizer } from '@angular/platform-browser';

@Injectable({
  providedIn: 'root',
})
export class ErrorFormatterService {
  constructor(private domSanitizer: DomSanitizer) {}

  format(error: any): string {
    let message = this.domSanitizer.sanitize(SecurityContext.HTML, error.error.message) ?? '';
    if (error.error.errors) {
      message += ':<ul>';
      for (const e of Object.values(error.error.errors)) {
        const sanE = this.domSanitizer.sanitize(SecurityContext.HTML, e);
        message += `<li>${sanE}</li>`;
      }
      message += '</ul>';
    } else {
      message += '.';
    }
    return message;
  }

  formatSimpleError(error: any): string {
    const jsonError = JSON.parse(error.error) || {};
    return jsonError?.message;
  }
}
