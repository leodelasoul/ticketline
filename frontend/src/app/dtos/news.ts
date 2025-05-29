import { Event } from './event';

export class News {
  id: number;
  title: string;
  summary: string;
  article: string;
  publishDate: string;
  event?: Event;
  image?: string;
  expirationDate: string;
}
export interface NewsCreateDto {
  title: string;
  summary: string;
  article: string;
  publishDate: string;
  eventId: number;
  image?: string;
  expirationDate: string;
}

export function convertFromNewsToCreateDto(news: News): NewsCreateDto {
  return {
    title: news.title,
    summary: news.summary,
    article: news.article,
    publishDate: news.publishDate,
    eventId: news.event?.id ?? null,
    image: news.image?.length ? news.image : undefined,
    expirationDate: news.expirationDate,
  };
}
export interface NewsListDto {
  id: number;
  title: string;
  summary: string;
  article: string;
  publishDate: string;
  eventName?: string;
  expirationDate: string;
}

export interface NewsSearchDto {
  searchTerm?: string;
  publishDateAfter?: string;
  expirationDateAfter?: string;
}

export interface NewsDetailDto {
  id: number;
  title: string;
  summary: string;
  article: string;
  publishDate: string;
  expirationDate: string;
  eventId?: number;
  imageUrl?: string;
}
