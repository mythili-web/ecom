import { ICountry } from 'app/entities/country/country.model';
import { IState } from 'app/entities/state/state.model';
import { ICity } from 'app/entities/city/city.model';
import { IPaymentMethodType } from 'app/entities/payment-method-type/payment-method-type.model';
import { IPaymentGateway } from 'app/entities/payment-gateway/payment-gateway.model';

export interface IRegionalPaymentMethod {
  id: number;
  isActive?: boolean | null;
  isDefault?: boolean | null;
  isPopular?: boolean | null;
  displayOrder?: number | null;
  localName?: string | null;
  localDescription?: string | null;
  minimumAmount?: number | null;
  maximumAmount?: number | null;
  dailyLimit?: number | null;
  monthlyLimit?: number | null;
  fees?: string | null;
  promotionalOffer?: string | null;
  complianceNotes?: string | null;
  kycRequired?: boolean | null;
  taxApplicable?: boolean | null;
  holidayRestrictions?: string | null;
  country?: Pick<ICountry, 'id'> | null;
  state?: Pick<IState, 'id'> | null;
  city?: Pick<ICity, 'id'> | null;
  paymentMethodType?: Pick<IPaymentMethodType, 'id'> | null;
  gateway?: Pick<IPaymentGateway, 'id'> | null;
}

export type NewRegionalPaymentMethod = Omit<IRegionalPaymentMethod, 'id'> & { id: null };
