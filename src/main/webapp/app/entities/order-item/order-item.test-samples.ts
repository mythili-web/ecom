import { IOrderItem, NewOrderItem } from './order-item.model';

export const sampleWithRequiredData: IOrderItem = {
  id: 62496,
  quantity: 85505,
  unitPrice: 70793,
  totalPrice: 30852,
  productName: 'Hat Ouguiya',
  productSku: 'Texas Wooden',
};

export const sampleWithPartialData: IOrderItem = {
  id: 96619,
  quantity: 7568,
  unitPrice: 17222,
  totalPrice: 3559,
  productName: 'input coherent',
  productSku: 'functionalities solid',
  productThumbnail: 'monetize time-frame Extension',
  variantInfo: 'workforce',
};

export const sampleWithFullData: IOrderItem = {
  id: 19499,
  quantity: 41907,
  unitPrice: 5244,
  totalPrice: 17838,
  discountAmount: 53940,
  taxAmount: 33639,
  productName: 'yellow Alaska',
  productSku: 'Cotton',
  productMainImage: 'EXE',
  productThumbnail: 'withdrawal',
  variantInfo: 'Togo communities',
};

export const sampleWithNewData: NewOrderItem = {
  quantity: 6441,
  unitPrice: 33785,
  totalPrice: 51024,
  productName: 'Health',
  productSku: 'maroon encryption Tuna',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
