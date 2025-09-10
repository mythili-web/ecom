import dayjs from 'dayjs/esm';

import { MediaType } from 'app/entities/enumerations/media-type.model';

import { IProductMedia, NewProductMedia } from './product-media.model';

export const sampleWithRequiredData: IProductMedia = {
  id: 72570,
  mediaUrl: 'Money task-force',
  mediaType: MediaType['PRODUCT_DEMO_VIDEO'],
  isActive: true,
  createdDate: dayjs('2025-09-09T23:51'),
};

export const sampleWithPartialData: IProductMedia = {
  id: 13868,
  mediaUrl: 'withdrawal',
  mediaType: MediaType['THUMBNAIL'],
  description: 'navigating',
  height: 41878,
  duration: 67425,
  isActive: false,
  isVariantSpecific: false,
  createdDate: dayjs('2025-09-10T09:14'),
};

export const sampleWithFullData: IProductMedia = {
  id: 29728,
  mediaUrl: 'Savings lime',
  mediaType: MediaType['HERO_IMAGE'],
  altText: 'context-sensitive Bedfordshire',
  title: 'Bedfordshire Mill',
  description: 'architectures',
  isMain: true,
  sortOrder: 99985,
  fileSize: 63676,
  mimeType: 'Supervisor Cambridgeshire',
  width: 76221,
  height: 54042,
  duration: 19717,
  thumbnailUrl: 'silver Jewelery collaborative',
  isActive: true,
  isVariantSpecific: false,
  createdDate: dayjs('2025-09-09T21:17'),
  modifiedDate: dayjs('2025-09-10T04:43'),
};

export const sampleWithNewData: NewProductMedia = {
  mediaUrl: 'Granite',
  mediaType: MediaType['THREE_SIXTY_VIEW'],
  isActive: true,
  createdDate: dayjs('2025-09-09T20:19'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
