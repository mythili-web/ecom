import dayjs from 'dayjs/esm';

import { AgentStatus } from 'app/entities/enumerations/agent-status.model';
import { ShiftType } from 'app/entities/enumerations/shift-type.model';

import { ISupportAgent, NewSupportAgent } from './support-agent.model';

export const sampleWithRequiredData: ISupportAgent = {
  id: 49971,
  firstName: 'Domenick',
  lastName: 'McKenzie',
  email: 'Einar_Jast@yahoo.com',
  status: AgentStatus['BUSY'],
  shift: ShiftType['AFTERNOON'],
  isOnline: false,
  isActive: true,
  createdDate: dayjs('2025-09-09T20:58'),
};

export const sampleWithPartialData: ISupportAgent = {
  id: 98468,
  firstName: 'Melyna',
  lastName: 'Roob',
  email: 'Dessie.Quigley15@yahoo.com',
  phone: '1-355-528-5057',
  languages: 'Tasty',
  currentTicketCount: 7186,
  status: AgentStatus['TRAINING'],
  shift: ShiftType['FLEXIBLE'],
  customerSatisfactionRating: 4,
  escalationRate: 35,
  isOnline: true,
  isActive: true,
  createdDate: dayjs('2025-09-10T08:11'),
};

export const sampleWithFullData: ISupportAgent = {
  id: 37061,
  firstName: 'Eusebio',
  lastName: 'Walker',
  email: 'Geovanny10@yahoo.com',
  phone: '799-409-0169 x7192',
  skills: 'Guatemala CSS',
  languages: 'pricing',
  specializations: 'Concrete Engineer',
  maxConcurrentTickets: 11,
  currentTicketCount: 91025,
  status: AgentStatus['TRAINING'],
  shift: ShiftType['FLEXIBLE'],
  timezone: 'Mouse Unbranded',
  averageResolutionTime: 46210,
  customerSatisfactionRating: 3,
  totalTicketsResolved: 1985,
  escalationRate: 0,
  hireDate: dayjs('2025-09-09'),
  lastLoginDate: dayjs('2025-09-09T19:29'),
  isOnline: false,
  isActive: false,
  createdDate: dayjs('2025-09-10T04:10'),
  updatedDate: dayjs('2025-09-10T13:50'),
  geoLocationIds: 'Alaska',
};

export const sampleWithNewData: NewSupportAgent = {
  firstName: 'Orie',
  lastName: 'Lakin',
  email: 'Dayana_Trantow@gmail.com',
  status: AgentStatus['BUSY'],
  shift: ShiftType['ROTATING'],
  isOnline: true,
  isActive: false,
  createdDate: dayjs('2025-09-10T11:02'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
