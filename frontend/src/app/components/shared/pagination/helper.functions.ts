import { formatDate } from '@angular/common';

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
