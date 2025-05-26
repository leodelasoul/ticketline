export interface Performance {
  id: number;
  startTime: string;
  duration: number;
  genre: string;
  stage: {
    id: number;
    name: string;
    venueId: number | null;
  };
  eventId: number;
  artist: {
    id: number;
    name: string;
  };
  prices: {
    id: number;
    price: number;
    sector: string;
  }[];
}
