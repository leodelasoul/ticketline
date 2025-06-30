import { formatDate } from '@angular/common';
import { ToastrService } from 'ngx-toastr';

export function parseLocalDateToString(dateStr: string): string {
  const [day, month, yearTime] = dateStr.split('/');
  const [year, time] = yearTime.split('T');
  const formatted = `${year}-${month}-${day}T${time}`;
  const parsedDate = new Date(formatted);
  return formatDate(parsedDate, "yyyy-MM-dd'T'HH:mm:ss", 'en-US');
}

export function parseLocalDate(dateStr: string): Date {
  const [day, month, yearTime] = dateStr.split('/');
  const [year] = yearTime.split('T');
  const formatted = `${year}-${month.padStart(2, '0')}-${day.padStart(2, '0')}`;
  const parsedDate = new Date(formatted);

  return parsedDate;
}

export function handleError(error: any, toastService: ToastrService): void {
  const errorMessages = [];
  if (error.status === 400) {
    if (error.error?.errors || error.error) {
      const extractedError = error.error.errors ? error.error.errors : error.error;
      for (const field in extractedError) {
        // eslint-disable-next-line no-prototype-builtins
        if (extractedError.hasOwnProperty(field)) {
          const formattedField = field.replace(/([A-Z])/g, ' $1').replace(/^./, str => str.toUpperCase());
          errorMessages.push(`<strong>${formattedField}:</strong> ${extractedError[field]}`);
        }
      }
    }
    toastService.error(`<div class="text-left">${errorMessages.join('<br>')}</div>`, 'Validation Errors', {
      enableHtml: true,
      timeOut: 10000,
      closeButton: true,
    });
  } else if (error.status === 413) {
    toastService.error(error.error.detail || 'An error occurred.', 'Error', {
      enableHtml: true,
      timeOut: 5000,
    });
  } else {
    toastService.error(error.error?.message || error.message || 'An unexpected error occurred', 'Error', {
      enableHtml: true,
      timeOut: 10000,
    });
  }

  function extractErrorMessage(error: any): string {
    if (typeof error?.error === 'object') {
      if (error.error.errors) {
        return Object.values(error.error.errors).join('\n');
      }
      return error.error.detail || error.error.message || error.error.error || 'An error occurred.';
    }

    if (typeof error?.error === 'string') {
      return error.error || 'Validation error';
    }

    return error.message || 'An unknown error occurred.';
  }
}
