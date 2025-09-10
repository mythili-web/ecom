import dayjs from 'dayjs/esm';

import { AddressType } from 'app/entities/enumerations/address-type.model';

import { IUserAddress, NewUserAddress } from './user-address.model';

export const sampleWithRequiredData: IUserAddress = {
  id: 45122,
  addressType: AddressType['SHIPPING'],
  addressLine1: 'navigate',
  createdDate: dayjs('2025-09-10T17:05'),
};

export const sampleWithPartialData: IUserAddress = {
  id: 68400,
  addressType: AddressType['SHIPPING'],
  addressLine1: 'Fantastic Highway quantifying',
  addressLine2: 'Intranet',
  landmark: 'Compatible',
  longitude: 98754,
  createdDate: dayjs('2025-09-10T13:49'),
  modifiedDate: dayjs('2025-09-09T18:59'),
};

export const sampleWithFullData: IUserAddress = {
  id: 34261,
  addressType: AddressType['WAREHOUSE'],
  addressLine1: 'Soft',
  addressLine2: 'Washington',
  landmark: 'Officer transmitter Avon',
  latitude: 33956,
  longitude: 61444,
  isDefault: true,
  isActive: true,
  createdDate: dayjs('2025-09-09T19:01'),
  modifiedDate: dayjs('2025-09-10T15:22'),
};

export const sampleWithNewData: NewUserAddress = {
  addressType: AddressType['OFFICE'],
  addressLine1: 'Norway',
  createdDate: dayjs('2025-09-10T02:49'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
