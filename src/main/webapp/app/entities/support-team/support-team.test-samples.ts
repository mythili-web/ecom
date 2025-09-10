import dayjs from 'dayjs/esm';

import { TeamType } from 'app/entities/enumerations/team-type.model';

import { ISupportTeam, NewSupportTeam } from './support-team.model';

export const sampleWithRequiredData: ISupportTeam = {
  id: 57764,
  teamName: 'dot-com',
  teamType: TeamType['TECHNICAL_SUPPORT'],
  isActive: true,
  createdDate: dayjs('2025-09-10T06:23'),
};

export const sampleWithPartialData: ISupportTeam = {
  id: 13710,
  teamName: 'Communications Pizza',
  teamType: TeamType['PHONE_SUPPORT'],
  maxMembers: 80,
  managerIds: 'Sudan Industrial',
  skills: 'value-added',
  customerSatisfactionRating: 0,
  isActive: true,
  createdDate: dayjs('2025-09-10T07:13'),
};

export const sampleWithFullData: ISupportTeam = {
  id: 54261,
  teamName: 'brand Frozen Practical',
  description: 'Refined Orchard transmit',
  teamType: TeamType['BILLING_SUPPORT'],
  maxMembers: 85,
  currentMemberCount: 77275,
  managerIds: 'synergistic',
  skills: 'disintermediate',
  categories: 'Rustic overriding leading-edge',
  operatingHours: 'Fresh',
  averageResolutionTime: 63142,
  customerSatisfactionRating: 1,
  isActive: false,
  createdDate: dayjs('2025-09-10T05:27'),
  updatedDate: dayjs('2025-09-10T00:17'),
  geoLocationIds: 'Programmable B2B',
};

export const sampleWithNewData: NewSupportTeam = {
  teamName: 'approach',
  teamType: TeamType['VIP_SUPPORT'],
  isActive: false,
  createdDate: dayjs('2025-09-09T19:08'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
