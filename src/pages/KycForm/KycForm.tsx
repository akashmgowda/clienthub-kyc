import { useEffect, useState, type FormEvent } from 'react';
import { Link, useParams } from 'react-router-dom';
import './KycForm.css';

import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useSelector } from 'react-redux';
import type { RootState } from '../../store/store';
import { kycApi, kycError, type KycData, type KycRecord } from '../../api/kyc';
type Field = Exclude<keyof KycData, 'declaration'>;
const initial: KycData = { firstName:'',lastName:'',email:'',phone:'',dateOfBirth:'',address1:'',city:'',state:'',postalCode:'',country:'India',documentType:'',documentNumber:'',declaration:false };
const steps = ['Personal details','Address','Identification','Review'];
const fields: Array<Array<{key:Field;label:string;type?:string;placeholder?:string}>> = [
  [{key:'firstName',label:'First name'},{key:'lastName',label:'Last name'},{key:'email',label:'Email address',type:'email'},{key:'phone',label:'Phone number',type:'tel'},{key:'dateOfBirth',label:'Date of birth',type:'date'}],
  [{key:'address1',label:'Street address'},{key:'city',label:'City'},{key:'state',label:'State / Province'},{key:'postalCode',label:'Postal code'},{key:'country',label:'Country'}],
  [{key:'documentNumber',label:'Document reference number'}]
];
function validateStep(step:number, data:KycData): string {
  if (step < 3) {
    const required = fields[step].find(field => !data[field.key].trim());
    if (required) return `${required.label} is required.`;
  }
  if (step === 0) {
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(data.email)) return 'Enter a valid email address.';
    if (!/^[+\d()\s-]{7,20}$/.test(data.phone)) return 'Enter a valid phone number.';
    if (data.dateOfBirth > new Date().toISOString().slice(0,10)) return 'Date of birth cannot be in the future.';
  }
  if (step === 2 && !data.documentType) return 'Select a document type.';
  if (step === 3 && !data.declaration) return 'Confirm the declaration before submitting.';
  return '';
}
export default function KycForm() {
  const {id}=useParams();
  const session=useSelector((state:RootState)=>state.auth.session);
  const query=useQuery({queryKey:['kyc',session?.email,id],queryFn:({signal})=>kycApi.get(id!,signal),enabled:!!id&&!!session});
  if(id && query.isPending) return <p role="status">Loading application…</p>;
  if(id && query.isError) return <main><p role="alert">{kycError(query.error)}</p><button onClick={()=>void query.refetch()}>Retry</button><Link to="/dashboard">Dashboard</Link></main>;
  return <KycEditor key={id??'new'} record={id?query.data:undefined}/>;
}
function KycEditor({record}:{record?:KycRecord}) {
  const [data,setData] = useState<KycData>(()=>({...initial,...(record?Object.fromEntries(Object.keys(initial).map(key=>[key,record[key as keyof KycData]??initial[key as keyof KycData]])):{})}));
  const [id,setId]=useState(record?.id);
  const readOnly=!!record&&record.status!=='DRAFT';
  const queryClient=useQueryClient();
  const mutation=useMutation({mutationFn:async (submit:boolean)=>{
    const saved=await kycApi.save(data,id);
    setId(saved.id);
    if(submit) return kycApi.submit(saved.id);
    return saved;
  },onSuccess:(saved)=>{
    setMessage('Draft saved to PostgreSQL.');
    if(saved.status==='PENDING_REVIEW') setSubmitted(true);
  },onError:e=>setError(kycError(e)),onSettled:()=>queryClient.invalidateQueries({queryKey:['kyc']})});
  const busy=mutation.isPending;
  const [step,setStep] = useState(0);
  const [message,setMessage] = useState('');
  const [error,setError] = useState('');
  const [submitted,setSubmitted] = useState(false);
  useEffect(() => { document.title = 'New KYC application | ClientHub'; }, []);
  function update(key:keyof KycData,value:string|boolean) {
    setData(previous => ({...previous,[key]:value}));
    setError(''); setMessage('');
  }
  function saveDraft() {
    if(busy||readOnly) return;
    setError('');setMessage('');mutation.mutate(false);
  }
  function next() {
    const validation = validateStep(step,data);
    if (validation) {setError(validation);return;}
    setError('');setMessage('');setStep(value => Math.min(value+1,3));
  }
  function submit(event:FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if(busy||readOnly) return;
    for (let i=0;i<4;i++) {
      const validation = validateStep(i,data);
      if (validation) {setStep(i);setError(validation);return;}
    }
    setError('');setMessage('');mutation.mutate(true);
  }
  if (submitted) return <main className="kyc-page"><section className="kyc-card kyc-success"><span className="kyc-check">✓</span><h1>Application submitted</h1><p>Your application is saved and pending review.</p><button onClick={() => {window.location.assign('/dashboard');}}>Return to dashboard</button><Link to="/dashboard-preview">Return to dashboard</Link></section></main>;
  return <main className="kyc-page">
    <header className="kyc-header"><Link to="/dashboard-preview">← Dashboard</Link><span>ClientHub / New application</span></header>
    <section className="kyc-card">
      <span className="kyc-kicker">KYC ONBOARDING</span>
      <h1>{readOnly?'View application':id?'Edit client application':'New client application'}</h1><p className="kyc-description">Drafts are saved to PostgreSQL. Use fictional data only.</p>
      <div className="kyc-steps" aria-label="Form progress">{steps.map((label,index) => <div key={label} className={`kyc-step ${index===step?'active':''} ${index<step?'completed':''}`} aria-current={index===step?'step':undefined}><span>{index+1}</span><small>{label}</small></div>)}</div>
      <form onSubmit={submit} noValidate>
        <fieldset disabled={busy||readOnly} style={{border:0,padding:0,margin:0,minWidth:0}}>
        <h2>{steps[step]}</h2>
        {step < 3 && <div className="kyc-fields">
          {fields[step].map(field => <label key={field.key}>{field.label}<input type={field.type || 'text'} value={data[field.key]} onChange={event=>update(field.key,event.target.value)} placeholder={field.placeholder || field.label} maxLength={field.key==='documentNumber'?50:field.key==='phone'?20:field.key==='firstName'||field.key==='lastName'?100:field.key==='email'?255:150} autoComplete="off" /></label>)}
          {step===2 && <label>Document type<select value={data.documentType} onChange={event=>update('documentType',event.target.value)}><option value="">Select a document</option><option value="Passport">Passport</option><option value="Driving licence">Driving licence</option><option value="National ID">National ID</option></select></label>}
        </div>}
        {step===2 && <p className="kyc-hint">Use fictional data only. Do not enter real identity document numbers in this demo.</p>}
        {step===3 && <><dl className="kyc-review">{(Object.entries(data) as Array<[keyof KycData,string|boolean]>).filter(([key])=>key!=='declaration').map(([key,value])=><div key={key}><dt>{key.replace(/([A-Z])/g,' $1')}</dt><dd>{String(value)}</dd></div>)}</dl><label className="kyc-declaration"><input type="checkbox" checked={data.declaration} onChange={event=>update('declaration',event.target.checked)} /> I confirm that the sample information is accurate for this demonstration.</label></>}
        </fieldset>
        {error && <p className="kyc-alert" role="alert">{error}</p>}
        {message && <p className="kyc-notice" role="status">{message}</p>}
        <div className="kyc-actions"><button type="button" className="kyc-secondary" disabled={busy||readOnly} onClick={saveDraft}>{busy?'Saving…':'Save draft'}</button><div className="kyc-navigation">{step>0 && <button type="button" className="kyc-secondary" onClick={()=>{setStep(value=>value-1);setError('');setMessage('');}}>Back</button>}{step<3?<button type="button" disabled={busy} onClick={readOnly?()=>setStep(v=>Math.min(v+1,3)):next}>Continue →</button>:<button type="submit" disabled={busy||readOnly}>Submit application</button>}</div></div>
      </form>
    </section>
  </main>;
}
