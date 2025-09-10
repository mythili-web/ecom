import { AddressType } from 'app/entities/enumerations/address-type.model';

import { IVendorAddress, NewVendorAddress } from './vendor-address.model';

export const sampleWithRequiredData: IVendorAddress = {
  id: 82025,
  addressType: AddressType['BILLING'],
  addressLine1: 'mobile',
};

export const sampleWithPartialData: IVendorAddress = {
  id: 85235,
  addressType: AddressType['WAREHOUSE'],
  addressLine1: 'redundant',
  addressLine2: 'Account',
};

export const sampleWithFullData: IVendorAddress = {
  id: 27876,
  addressType: AddressType['OFFICE'],
  addressLine1: 'Intelligent reinvent',
  addressLine2: 'Keyboard input',
  isDefault: false,
};

export const sampleWithNewData: NewVendorAddress = {
  addressType: AddressType['BILLING'],
  addressLine1: 'Direct',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
