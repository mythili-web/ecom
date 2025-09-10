import dayjs from 'dayjs/esm';

import { BusinessType } from 'app/entities/enumerations/business-type.model';

import { IVendor, NewVendor } from './vendor.model';

export const sampleWithRequiredData: IVendor = {
  id: 34571,
  name: 'innovate Account',
  email: 'Hubert.Gleichner42@hotmail.com',
  phone: '(457) 217-7675',
  isActive: false,
};

export const sampleWithPartialData: IVendor = {
  id: 3250,
  name: 'purple Burundi engage',
  companyName: 'communities',
  email: 'Christop9@gmail.com',
  phone: '406-990-8208 x4458',
  description: '../fake-data/blob/hipster.txt',
  isActive: true,
  verificationDate: dayjs('2025-09-10T09:21'),
  businessType: BusinessType['PARTNERSHIP'],
  taxNumber: 'disintermediate systems',
  joinedDate: dayjs('2025-09-10T09:02'),
  lastActiveDate: dayjs('2025-09-10T09:57'),
};

export const sampleWithFullData: IVendor = {
  id: 94290,
  name: 'Sausages',
  companyName: 'Optimization',
  email: 'Lauretta42@hotmail.com',
  phone: '1-474-992-8660',
  website: 'Gorgeous withdrawal transmitting',
  description: '../fake-data/blob/hipster.txt',
  logo: 'Garden',
  rating: 0,
  isActive: false,
  isVerified: false,
  verificationDate: dayjs('2025-09-10T01:36'),
  commissionRate: 84,
  businessType: BusinessType['PARTNERSHIP'],
  taxNumber: 'GB',
  businessLicense: 'redefine Somali Crest',
  bankAccountDetails: 'Jewelery Intelligent',
  joinedDate: dayjs('2025-09-10T12:01'),
  lastActiveDate: dayjs('2025-09-10T16:17'),
};

export const sampleWithNewData: NewVendor = {
  name: 'action-items bandwidth',
  email: 'Guy_DuBuque@gmail.com',
  phone: '1-846-794-5766 x6253',
  isActive: false,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
