import dayjs from 'dayjs/esm';
import { IUser } from 'app/entities/user/user.model';
import { IInventory } from 'app/entities/inventory/inventory.model';
import { MovementType } from 'app/entities/enumerations/movement-type.model';

export interface IStockMovement {
  id: number;
  movementType?: MovementType | null;
  quantity?: number | null;
  previousStock?: number | null;
  currentStock?: number | null;
  reason?: string | null;
  referenceNumber?: string | null;
  movementDate?: dayjs.Dayjs | null;
  notes?: string | null;
  createdDate?: dayjs.Dayjs | null;
  modifiedDate?: dayjs.Dayjs | null;
  createdBy?: Pick<IUser, 'id'> | null;
  modifiedBy?: Pick<IUser, 'id'> | null;
  inventory?: Pick<IInventory, 'id'> | null;
}

export type NewStockMovement = Omit<IStockMovement, 'id'> & { id: null };
