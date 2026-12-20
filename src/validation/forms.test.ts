import { describe, expect, it } from 'vitest';
import { kycSchema, loginSchema, validateKycStep } from './forms';

const valid = {
  firstName:'Test', lastName:'Client', email:'test@example.com', phone:'+91 9999999999',
  dateOfBirth:'1990-01-01', address1:'Sample Street', city:'Bengaluru', state:'Karnataka',
  postalCode:'000000', country:'India', documentType:'Passport', documentNumber:'FAKE123',
  declaration:true
};

describe('KYC validation', () => {
  it('allows a valid complete application', () => expect(kycSchema.safeParse(valid).success).toBe(true));
  it('does not require future steps when validating personal information', () => expect(validateKycStep(0,{...valid,address1:'',declaration:false})).toBe(''));
  it('rejects a blank name and incorrect email', () => {
    expect(validateKycStep(0,{...valid,firstName:'   '})).not.toBe('');
    expect(kycSchema.safeParse({...valid,email:'bad'}).success).toBe(false);
  });
  it('rejects a nonexistent date and a future date', () => {
    expect(kycSchema.safeParse({...valid,dateOfBirth:'2000-02-31'}).success).toBe(false);
    expect(kycSchema.safeParse({...valid,dateOfBirth:'2099-01-01'}).success).toBe(false);
  });
  it('requires supported identification and agreement', () => {
    expect(validateKycStep(2,{...valid,documentType:'Unknown'})).not.toBe('');
    expect(validateKycStep(3,{...valid,declaration:false})).not.toBe('');
  });
  it('validates sign-in fields', () => {
    expect(loginSchema.safeParse({email:'test@example.com',password:'example-password'}).success).toBe(true);
    expect(loginSchema.safeParse({email:'invalid',password:'short'}).success).toBe(false);
  });
});
