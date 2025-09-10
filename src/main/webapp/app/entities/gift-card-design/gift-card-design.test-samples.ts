import dayjs from 'dayjs/esm';

import { GiftCardCategory } from 'app/entities/enumerations/gift-card-category.model';

import { IGiftCardDesign, NewGiftCardDesign } from './gift-card-design.model';

export const sampleWithRequiredData: IGiftCardDesign = {
  id: 64113,
  name: 'demand-driven',
  imageUrl: 'compressing',
  category: GiftCardCategory['FATHERS_DAY'],
  isActive: true,
};

export const sampleWithPartialData: IGiftCardDesign = {
  id: 94756,
  name: 'firewall COM',
  imageUrl: 'eco-centric Handmade Pizza',
  category: GiftCardCategory['GENERAL'],
  isActive: true,
  occasionTags: 'system calculating project',
  designTemplate: 'platforms global',
  createdAt: dayjs('2025-09-10T13:40'),
};

export const sampleWithFullData: IGiftCardDesign = {
  id: 60721,
  name: 'transmitting',
  description: 'deposit',
  imageUrl: 'initiatives synthesize Keyboard',
  thumbnailUrl: 'CSS Cambridgeshire invoice',
  category: GiftCardCategory['ANNIVERSARY'],
  isActive: false,
  isDefault: true,
  sortOrder: 81635,
  occasionTags: 'Oregon markets Wooden',
  colorScheme: 'indexing cross-platform',
  designTemplate: 'payment convergence',
  createdAt: dayjs('2025-09-10T06:28'),
};

export const sampleWithNewData: NewGiftCardDesign = {
  name: 'Borders payment',
  imageUrl: 'focus',
  category: GiftCardCategory['MOTHERS_DAY'],
  isActive: false,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
