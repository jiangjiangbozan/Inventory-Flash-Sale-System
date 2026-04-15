export interface SeckillActivity {
  activityId: number;
  productId: number;
  productName: string | null;
  seckillPrice: number;
  stock: number;
  status: number;
  startTime: string;
  endTime: string;
}

export interface SeckillSubmitResponse {
  activityId: number;
  userId: number;
  message: string;
}

