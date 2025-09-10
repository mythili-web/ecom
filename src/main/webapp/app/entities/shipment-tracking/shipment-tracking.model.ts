import dayjs from 'dayjs/esm';
import { ICity } from 'app/entities/city/city.model';
import { IState } from 'app/entities/state/state.model';
import { ICountry } from 'app/entities/country/country.model';
import { IShipment } from 'app/entities/shipment/shipment.model';
import { ShipmentStatus } from 'app/entities/enumerations/shipment-status.model';

export interface IShipmentTracking {
  id: number;
  status?: ShipmentStatus | null;
  location?: string | null;
  timestamp?: dayjs.Dayjs | null;
  description?: string | null;
  isPublic?: boolean | null;
  carrierCode?: string | null;
  facilityName?: string | null;
  nextExpectedUpdate?: dayjs.Dayjs | null;
  deliveryException?: boolean | null;
  exceptionReason?: string | null;
  city?: Pick<ICity, 'id'> | null;
  state?: Pick<IState, 'id'> | null;
  country?: Pick<ICountry, 'id'> | null;
  shipment?: Pick<IShipment, 'id'> | null;
}

export type NewShipmentTracking = Omit<IShipmentTracking, 'id'> & { id: null };
