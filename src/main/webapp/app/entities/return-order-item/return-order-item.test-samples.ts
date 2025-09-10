import { ItemCondition } from 'app/entities/enumerations/item-condition.model';

import { IReturnOrderItem, NewReturnOrderItem } from './return-order-item.model';

export const sampleWithRequiredData: IReturnOrderItem = {
  id: 43704,
  quantity: 5614,
  unitPrice: 16978,
  totalPrice: 84948,
  condition: ItemCondition['OPENED'],
};

export const sampleWithPartialData: IReturnOrderItem = {
  id: 8811,
  quantity: 70796,
  unitPrice: 56961,
  totalPrice: 42598,
  condition: ItemCondition['USED'],
};

export const sampleWithFullData: IReturnOrderItem = {
  id: 66578,
  quantity: 87179,
  unitPrice: 91724,
  totalPrice: 57122,
  condition: ItemCondition['DAMAGED'],
  reason: 'architect Diverse',
  images: 'auxiliary alarm',
};

export const sampleWithNewData: NewReturnOrderItem = {
  quantity: 66909,
  unitPrice: 56016,
  totalPrice: 11398,
  condition: ItemCondition['DAMAGED'],
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
