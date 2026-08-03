export interface Customer {
  id: number;
  fullName: string;
  email: string;
  username: string;
}

export interface Author {
  id: number;
  name: string;
  email?: string;
  description?: string;
}

export interface Audiobook {
  id: number;
  title: string;
  author: string;
  narrator: string;
  description: string;
  price: number;
  rating: number;
  coverImageUrl?: string;
  audioUrl?: string;
  sampleUrl?: string;
  isInCart?: boolean;
  isOwned?: boolean;
}

export interface CartItem {
  id: number;
  audiobook: Audiobook;
  priceSnapshot: number;
}

export interface Cart {
  cartId: number;
  items: CartItem[];
  total: number;
}

export interface PaymentCard {
  id: number;
  maskedPan: string;
  cardType: 'Credit' | 'Debit';
  expiresOn: string;
  holderName: string;
  tokenizedNumber: string;
}

