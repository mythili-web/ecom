import { AddressType } from 'app/entities/enumerations/address-type.model';

import { IOrderAddress, NewOrderAddress } from './order-address.model';

export const sampleWithRequiredData: IOrderAddress = {
  id: 36714,
  type: AddressType['BILLING'],
  firstName: 'Wilfrid',
  lastName: 'Purdy',
  addressLine1: 'Rhode',
};

export const sampleWithPartialData: IOrderAddress = {
  id: 93730,
  type: AddressType['BILLING'],
  firstName: 'Ada',
  lastName: 'Mohr',
  email: 'Meagan_Boehm@gmail.com',
  phone: '1-472-834-5807 x1884',
  addressLine1: 'ADP Branding',
  landmark: 'unleash generate Grocery',
};

export const sampleWithFullData: IOrderAddress = {
  id: 42081,
  type: AddressType['SHIPPING'],
  firstName: 'Mariela',
  lastName: 'Deckow',
  email: 'Zack_MacGyver@gmail.com',
  phone: '722-828-4679 x788',
  addressLine1: 'Metal channels Accounts',
  addressLine2: 'driver synergistic Cambridgeshire',
  landmark: 'bottom-line Cambridgeshire',
};

export const sampleWithNewData: NewOrderAddress = {
  type: AddressType['SHIPPING'],
  firstName: 'Gregg',
  lastName: 'Collier',
  addressLine1: 'payment',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
