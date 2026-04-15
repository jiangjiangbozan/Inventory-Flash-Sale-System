export interface Product {
  id: number;
  name: string;
  price: number;
  description: string | null;
  status: number;
  createdTime: string;
}

export interface PageResponse<T> {
  items: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

