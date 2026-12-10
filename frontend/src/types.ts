// These interfaces describe the JSON returned by the Spring Boot REST API.
export interface User {
  id: number;
  fullName: string;
  email: string;
  role: 'CUSTOMER' | 'ADMIN';
}

export interface RestaurantTable {
  id: number;
  tableNumber: number;
  capacity: number;
}

export interface MenuItem {
  id: number;
  name: string;
  category: string;
  price: number;
  availablePortions: number;
}

export type ReservationStatus = 'CONFIRMED' | 'CANCELLED';

export interface TableReservation {
  id: number;
  userId: number;
  customer: string;
  tableId: number;
  tableNumber: number;
  reservationDate: string;
  reservationTime: string;
  partySize: number;
  contactNumber: string;
  status: ReservationStatus;
}

export interface FoodReservationItem {
  menuItemId: number;
  name: string;
  price: number;
  quantity: number;
}

export interface FoodReservation {
  id: number;
  userId: number;
  customer: string;
  tableReservationId: number | null;
  reservationDate: string;
  status: ReservationStatus;
  items: FoodReservationItem[];
  total: number;
}

export interface TableForm {
  tableId: string;
  reservationDate: string;
  reservationTime: string;
  partySize: number | string;
  contactNumber: string;
}

export interface FoodForm {
  tableReservationId: string;
  reservationDate: string;
  quantities: Record<number, number | string>;
}

export interface TableCatalogForm {
  tableNumber: string | number;
  capacity: string | number;
}

export interface MenuCatalogForm {
  name: string;
  category: string;
  price: string | number;
  availablePortions: string | number;
}
