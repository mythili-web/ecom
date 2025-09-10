import dayjs from 'dayjs/esm';
import { ICountry } from 'app/entities/country/country.model';
import { ServiceLevel } from 'app/entities/enumerations/service-level.model';

export interface IShippingMethod {
  id: number;
  name?: string | null;
  code?: string | null;
  description?: string | null;
  carrier?: string | null;
  deliveryTime?: string | null;
  trackingRequired?: boolean | null;
  signatureRequired?: boolean | null;
  insuranceAvailable?: boolean | null;
  isActive?: boolean | null;
  sortOrder?: number | null;
  estimatedMinDays?: number | null;
  estimatedMaxDays?: number | null;
  isDefault?: boolean | null;
  availableForCod?: boolean | null;
  maxWeight?: number | null;
  maxDimensions?: string | null;
  serviceLevel?: ServiceLevel | null;
  createdAt?: dayjs.Dayjs | null;
  updatedAt?: dayjs.Dayjs | null;
  country?: Pick<ICountry, 'id'> | null;
}

export type NewShippingMethod = Omit<IShippingMethod, 'id'> & { id: null };
