import { EventTypeEnum } from '../enums/event-type.enum';
import { Venue } from './venue';

//TODO Venue?
export interface Event {
  id?: number;
  name: string;
  description?: string;
  type: EventTypeEnum;
}

export interface EventListDto {
  id: number;
  name: string;
  description: string;
  type: string;
  hasImage: boolean;
  lowestPrice: number;
  firstPerformanceDate: string;
  lastPerformanceDate: string;
  numberOfPerformances: number;
  city: string;
  venueName: string;
}

export interface EventDto {
  id: number;
  name: string;
  description: string;
  type: string;
  hasImage: boolean;
  lowestPrice: number;
  firstPerformanceDate: string;
  lastPerformanceDate: string;
  numberOfPerformances: number;
  venue: {
    id: number;
    name: string;
    street: string;
    city: string;
    country: string;
    zipCode: string;
  };
}

export interface EventSearchDto {
  searchTerm?: string;
  type?: string;
  dateAfter?: string;
  dateBefore?: string;
  priceHigherThan?: number;
  priceLowerThan?: number;
  onlyUpcoming?: boolean;
}

export function convertEventListDtoToEvent(dto: EventListDto): Event {
  return {
    id: dto.id,
    name: dto.name,
    description: dto.description,
    type: dto.type as EventTypeEnum,
  };
}

export interface TopEventDto {
  id: number;
  name: string;
  type: string;
  hasImage: boolean;
  ticketsSold: number;
  lowestPrice: number;
}
