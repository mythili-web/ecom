import { IRegionalPaymentMethod, NewRegionalPaymentMethod } from './regional-payment-method.model';

export const sampleWithRequiredData: IRegionalPaymentMethod = {
  id: 95121,
  isActive: true,
};

export const sampleWithPartialData: IRegionalPaymentMethod = {
  id: 98550,
  isActive: false,
  localDescription: 'Dynamic input',
};

export const sampleWithFullData: IRegionalPaymentMethod = {
  id: 87972,
  isActive: false,
  isDefault: true,
  isPopular: false,
  displayOrder: 31617,
  localName: 'quantifying backing',
  localDescription: 'connect Louisiana',
  minimumAmount: 18610,
  maximumAmount: 75531,
  dailyLimit: 27386,
  monthlyLimit: 2372,
  fees: 'FTP',
  promotionalOffer: 'Market Plastic auxiliary',
  complianceNotes: 'transmitting',
  kycRequired: true,
  taxApplicable: true,
  holidayRestrictions: 'Fresh turquoise dot-com',
};

export const sampleWithNewData: NewRegionalPaymentMethod = {
  isActive: true,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
