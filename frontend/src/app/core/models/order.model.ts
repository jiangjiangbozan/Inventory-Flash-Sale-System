export interface CreateOrderRequest {
  items: Array<{
    productId: number;
    quantity: number;
  }>;
}

export interface OrderItem {
  orderItemId: number;
  productId: number;
  quantity: number;
  price: number;
}

export interface OrderRecord {
  orderId: number;
  userId: number;
  totalPrice: number;
  orderType: number;
  seckillActivityId: number | null;
  status: number;
  createdTime: string;
  items: OrderItem[];
}
