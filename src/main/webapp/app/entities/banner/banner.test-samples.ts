import dayjs from 'dayjs/esm';

import { LinkType } from 'app/entities/enumerations/link-type.model';
import { BannerPosition } from 'app/entities/enumerations/banner-position.model';

import { IBanner, NewBanner } from './banner.model';

export const sampleWithRequiredData: IBanner = {
  id: 74804,
  title: 'Towels',
  imageUrl: 'cultivate invoice archive',
  position: BannerPosition['HOME_SECONDARY'],
  isActive: true,
};

export const sampleWithPartialData: IBanner = {
  id: 75611,
  title: 'cyan Concrete 1080p',
  description: 'deposit',
  imageUrl: 'solutions silver',
  linkUrl: 'Loti transmitting',
  linkType: LinkType['EXTERNAL'],
  position: BannerPosition['CATEGORY_TOP'],
  startDate: dayjs('2025-09-10T01:01'),
  isActive: false,
  clickCount: 4155,
  targetAudience: 'AI Checking',
};

export const sampleWithFullData: IBanner = {
  id: 73683,
  title: 'hybrid deposit integrate',
  description: 'Bedfordshire Kyat',
  imageUrl: 'open-source budgetary',
  mobileImageUrl: 'national Optimization asymmetric',
  linkUrl: 'Berkshire',
  linkType: LinkType['EXTERNAL'],
  position: BannerPosition['HOME_HERO'],
  startDate: dayjs('2025-09-10T15:42'),
  endDate: dayjs('2025-09-10T05:08'),
  isActive: false,
  priority: 17322,
  clickCount: 62600,
  impressionCount: 79719,
  targetAudience: 'Guam Washington',
  deviceType: 'Lesotho',
};

export const sampleWithNewData: NewBanner = {
  title: 'open transition District',
  imageUrl: 'Bridge 24/7',
  position: BannerPosition['CHECKOUT'],
  isActive: true,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
