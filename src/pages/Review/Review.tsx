import { useState } from 'react';
import { Link } from 'react-router-dom';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { kycApi, kycError } from '../../api/kyc';
import Button from '../../components/common/Button';
import Loader from '../../components/common/Loader';
import Alert from '../../components/common/Alert';

export default function Review() {
  const [selected, setSelected] = useState<string>();
  const [note, setNote] = useState('');
  const queryClient = useQueryClient();
  const queue = useQuery({ queryKey: ['reviews'], queryFn: ({signal}) => kycApi.reviews(signal) });
  const record = queue.data?.find(r => r.id === selected);
  const decision = useMutation({
    mutationFn: ({id,status}:{id:string;status:'APPROVED'|'NEEDS_CHANGES'}) => kycApi.review(id,status,note),
    onSuccess: async () => {
      setSelected(undefined); setNote('');
      await Promise.all([queryClient.invalidateQueries({queryKey:['reviews']}),queryClient.invalidateQueries({queryKey:['kyc']}),queryClient.invalidateQueries({queryKey:['audit']})]);
    }
  });
  return <main className="min-h-screen bg-slate-50 p-6 md:p-10 text-slate-900">
    <Link to="/dashboard">← Dashboard</Link>
    <h1 className="text-3xl font-bold">Review queue</h1>
    <p>Submitted applications assigned to other users. Review fictional data only.</p>
    {queue.isPending && <Loader />}
    {queue.isError && <Alert>{kycError(queue.error)} <Button onClick={()=>void queue.refetch()}>Retry</Button></Alert>}
    {decision.isError && <Alert>{kycError(decision.error)}</Alert>}
    {decision.isSuccess && <Alert error={false}>Review decision saved.</Alert>}
    {queue.isSuccess && !queue.data.length && <p>No applications awaiting review.</p>}
    <div className="grid gap-4 md:grid-cols-2">
      <section className="rounded-xl bg-white p-5 border border-solid border-slate-200">
        <h2>Pending applications</h2>
        {queue.data?.map(r => <div key={r.id} className="border-b border-solid border-slate-200 py-3 flex justify-between items-center gap-3">
          <div><strong>{r.firstName} {r.lastName}</strong><p className="text-sm text-slate-600 break-all">{r.id}</p></div>
          <Button disabled={decision.isPending} onClick={()=>{setSelected(r.id);setNote('');decision.reset();}}>Review</Button>
        </div>)}
      </section>
      {record && <section className="rounded-xl bg-white p-5 border border-solid border-slate-200">
        <h2>Application details</h2>
        <dl className="grid grid-cols-2 gap-3 text-sm break-words">
          {Object.entries(record).filter(([key])=>!['id','status','createdAt','updatedAt','version','reviewNote'].includes(key)).map(([key,value])=><div key={key}><dt className="text-slate-600">{key.replace(/([A-Z])/g,' $1')}</dt><dd className="m-0 font-semibold">{String(value??'')}</dd></div>)}
        </dl>
        <label className="flex flex-col gap-2">Review note (required for changes)<textarea maxLength={500} value={note} onChange={e=>setNote(e.target.value)} className="rounded-lg border border-solid border-slate-300 p-3" rows={4} /></label>
        <div className="flex flex-wrap gap-2 mt-4">
          <Button disabled={decision.isPending} onClick={()=>decision.mutate({id:record.id,status:'APPROVED'})}>Approve</Button>
          <Button disabled={decision.isPending||!note.trim()} onClick={()=>decision.mutate({id:record.id,status:'NEEDS_CHANGES'})}>Request changes</Button>
        </div>
      </section>}
    </div>
  </main>;
}
