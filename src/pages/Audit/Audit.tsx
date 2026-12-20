import { useQuery } from '@tanstack/react-query';
import { Link } from 'react-router-dom';
import { api } from '../../api/client';
import Alert from '../../components/common/Alert';
import Button from '../../components/common/Button';
import Loader from '../../components/common/Loader';
type Event = { id:string; applicationId:string; actor:string; action:string; occurredAt:string };
export default function Audit() {
  const query = useQuery({queryKey:['audit'], queryFn:async({signal})=>(await api.get<Event[]>('/audit',{signal})).data, refetchInterval:10000});
  return <main className="min-h-screen bg-slate-50 p-6 md:p-10 text-slate-900">
    <Link to="/dashboard">← Dashboard</Link><h1 className="text-3xl font-bold">Audit trail</h1>
    <p>Latest 100 KYC lifecycle events. New events may take a few seconds to appear.</p>
    <Button onClick={()=>void query.refetch()}>Refresh</Button>
    {query.isPending && <Loader />}
    {query.isError && <Alert>Audit service unavailable. Try refreshing.</Alert>}
    {query.isSuccess && !query.data.length && <p>No events recorded yet.</p>}
    {query.data && <div className="overflow-auto mt-5 bg-white rounded-xl"><table><thead><tr><th>Time</th><th>Actor</th><th>Action</th><th>Application</th></tr></thead><tbody>{query.data.map(e=><tr key={e.id}><td>{new Date(e.occurredAt).toLocaleString()}</td><td>{e.actor}</td><td>{e.action}</td><td>{e.applicationId}</td></tr>)}</tbody></table></div>}
  </main>;
}
