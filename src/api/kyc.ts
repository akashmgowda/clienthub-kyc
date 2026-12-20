import { api } from './client';
import axios from 'axios';
export type KycData = {
 firstName:string; lastName:string; email:string; phone:string; dateOfBirth:string;
 address1:string; city:string; state:string; postalCode:string; country:string;
 documentType:string; documentNumber:string; declaration:boolean;
};
export type KycRecord = KycData & {id:string; status:'DRAFT'|'PENDING_REVIEW'|'APPROVED'|'NEEDS_CHANGES'; createdAt:string; updatedAt:string; reviewNote?:string; version?:number};
export const kycApi = {
 list: async (signal?:AbortSignal) => (await api.get<KycRecord[]>('/kyc',{signal})).data,
 get: async (id:string,signal?:AbortSignal) => (await api.get<KycRecord>('/kyc/'+id,{signal})).data,
 save: async (data:KycData,id?:string,version?:number) => (id ? await api.put<KycRecord>('/kyc/'+id,{...data,email:data.email||null,version}) : await api.post<KycRecord>('/kyc',{...data,email:data.email||null,version})).data,
 submit: async (id:string) => (await api.post<KycRecord>('/kyc/'+id+'/submit')).data,
 reviews: async (signal?:AbortSignal) => (await api.get<KycRecord[]>('/kyc/reviews',{signal})).data,
 review: async (id:string,status:'APPROVED'|'NEEDS_CHANGES',note:string) => (await api.post<KycRecord>('/kyc/'+id+'/review',{status,note})).data,
 remove: async (id:string) => { await api.delete('/kyc/'+id); }
};
export function kycError(error:unknown) {
 if(axios.isAxiosError(error)) {
  const status=error.response?.status;
  if(status===400) return 'Check the application fields and declaration.';
  if(status===409) return 'Application is no longer editable or has changed. Return to the dashboard and reload.';
  if(status===404) return 'Application not found.';
  if(status===401||status===403) return 'Your session or permissions do not allow this action.';
 }
 return 'Request failed. Check the backend connection and try again.';
}

