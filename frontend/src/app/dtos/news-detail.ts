export interface NewsDetail {
  id: number;
  title: string;
  summary: string;
  publishDate: string;
  image?: string;
  article: string;
  eventId?: number;
  expirationDate: string;
}
