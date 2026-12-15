import { z } from 'zod';
import type { KycData } from '../api/kyc';

export const loginSchema = z.object({
 email: z.string().trim().email('Enter a valid email address.'),
 password: z.string().min(8,'Password must contain at least 8 characters.'),
});
export type LoginValues = z.infer<typeof loginSchema>;
const required = (label:string,max=150) => z.string().trim().min(1,label+' is required.').max(max,label+' is too long.');
export const kycSchema = z.object({
 firstName:required('First name',100),lastName:required('Last name',100),
 email:required('Email',255).email('Enter a valid email address.'),
 phone:required('Phone',20).regex(/^[+\d()\s-]{7,20}$/,'Enter a valid phone number.'),
 dateOfBirth:z.string().refine(v=>/^\d{4}-\d{2}-\d{2}$/.test(v)&&Number.isFinite(Date.parse(v))&&new Date(v).toISOString().slice(0,10)===v&&v<=new Date().toISOString().slice(0,10),'Enter a valid date of birth, not in the future.'),
 address1:required('Street address'),city:required('City'),state:required('State / Province'),postalCode:required('Postal code'),country:required('Country'),
 documentType:z.string().refine(v=>['Passport','Driving licence','National ID'].includes(v),'Select a document type.'),
 documentNumber:required('Document reference number',50),
 declaration:z.boolean().refine(v=>v,'Confirm the declaration before submitting.'),
});
export const stepSchemas = [
 kycSchema.pick({firstName:true,lastName:true,email:true,phone:true,dateOfBirth:true}),
 kycSchema.pick({address1:true,city:true,state:true,postalCode:true,country:true}),
 kycSchema.pick({documentType:true,documentNumber:true}),
 kycSchema.pick({declaration:true}),
];
export function validateKycStep(step:number,data:KycData):string {
 const result=stepSchemas[step].safeParse(data);
 return result.success?'':result.error.issues[0]?.message??'Check the form fields.';
}
