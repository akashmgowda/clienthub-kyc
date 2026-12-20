import { useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import './Dashboard.css';
import { useDebouncedValue } from '../../hooks/useDebouncedValue';
import Input from '../../components/common/Input';
import Button from '../../components/common/Button';
import Loader from '../../components/common/Loader';
import Alert from '../../components/common/Alert';
import { useDispatch, useSelector } from 'react-redux';
import { signedOut } from '../../store/authSlice';
import type { RootState } from '../../store/store';

import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { kycApi, kycError, type KycRecord } from '../../api/kyc';
type Status = 'Draft' | 'Pending Review' | 'Approved' | 'Needs Changes';
type Client = { id: string; name: string; email: string; city: string; status: Status; updated: string };

const statusLabels: Record<KycRecord['status'],Status> = {DRAFT:'Draft',PENDING_REVIEW:'Pending Review',APPROVED:'Approved',NEEDS_CHANGES:'Needs Changes'};

const statuses: Array<Status | 'All'> = ['All', 'Draft', 'Pending Review', 'Approved', 'Needs Changes'];

export default function Dashboard() {
  const dispatch = useDispatch();
  const session = useSelector((state: RootState) => state.auth.session);
  const [search, setSearch] = useState('');
  const debouncedSearch = useDebouncedValue(search);
  const [filter, setFilter] = useState<Status | 'All'>('All');
  const [selected, setSelected] = useState<Client | null>(null);

  const queryClient=useQueryClient();
  const query=useQuery({queryKey:['kyc',session?.email],queryFn:({signal})=>kycApi.list(signal),enabled:!!session});
  const removal=useMutation({mutationFn:kycApi.remove,onSuccess:()=>{setSelected(null);return queryClient.invalidateQueries({queryKey:['kyc']});}});
  const clients:Client[]=useMemo(()=>(query.data??[]).map(r=>({id:r.id,name:[r.firstName,r.lastName].filter(Boolean).join(' ')||'Untitled draft',email:r.email||'',city:r.city||'',status:statusLabels[r.status],updated:r.updatedAt.slice(0,10)})),[query.data]);
  const filtered = useMemo(() => clients.filter(client => {
    const matchesSearch = [client.name, client.email, client.city, client.id].some(value =>
      value.toLowerCase().includes(debouncedSearch.trim().toLowerCase())
    );
    return matchesSearch && (filter === 'All' || client.status === filter);
  }),[clients,debouncedSearch,filter]);

  const count = (status: Status) => clients.filter(client => client.status === status).length;

  return (
    <div className="dashboard-shell">
      <aside className="dashboard-sidebar">
        <a href="/" className="dashboard-brand"><span>C</span> ClientHub</a>
        <nav aria-label="Main navigation">
          <span className="nav-active">▦ &nbsp; Overview</span>
          {session?.role === "ADMIN" && <><Link className="nav-link" to="/reviews">Review queue</Link><Link className="nav-link" to="/audit">Audit trail</Link></>}
        </nav>
        <div className="sidebar-foot">LOCAL KYC<br /><small>{session?.email} · {session?.role}</small></div>
      </aside>
      <main className="dashboard-main">
        <header className="dashboard-topbar">
          <div><span className="dashboard-eyebrow">CLIENT OPERATIONS</span><h1>Overview</h1><p>Track onboarding and KYC reviews in one place.</p></div>
          <button type="button" className="back-link" onClick={() => dispatch(signedOut())}>Sign out</button>
        </header>
        <div className="demo-notice" role="note">Use fictional data only. Applications are saved to the local database.</div>
        {query.isPending && <Loader label="Loading applications…" />}
        {query.isError && <Alert>{kycError(query.error)} <Button onClick={()=>void query.refetch()}>Retry</Button></Alert>}
        {removal.isError && <Alert>{kycError(removal.error)}</Alert>}
        <section className="stats-grid" aria-label="KYC status summary">
          <article className="stat-card"><span>Total applications</span><strong>{clients.length}</strong><small>Your applications</small></article>
          <article className="stat-card"><span>Pending review</span><strong>{count('Pending Review')}</strong><small>Awaiting approval</small></article>
          <article className="stat-card"><span>Approved</span><strong>{count('Approved')}</strong><small>Completed reviews</small></article>
          <article className="stat-card"><span>Needs changes</span><strong>{count('Needs Changes')}</strong><small>Action required</small></article>
        </section>
        <section className="clients-panel" aria-labelledby="clients-title">
          <div className="panel-heading"><div><h2 id="clients-title">Client applications</h2><p>Search and filter onboarding records.</p></div><div style={{display:"flex",alignItems:"center",gap:16}}><span className="results-count">{filtered.length} results</span><Link to="/kyc/new" style={{background:"#1d4ed8",color:"white",borderRadius:8,padding:"11px 15px",fontSize:13,fontWeight:700,textDecoration:"none"}}>+ New KYC application</Link></div></div>
          <div className="table-controls">
            <div className="search-label"><Input label="Search clients" type="search" value={search} onChange={event => setSearch(event.target.value)} placeholder="Name, email, city or ID" /></div>
            <label className="filter-label">Status<select value={filter} onChange={event => setFilter(event.target.value as Status | 'All')}>{statuses.map(status => <option key={status} value={status}>{status === 'All' ? 'All statuses' : status}</option>)}</select></label>
          </div>
          <div className="table-scroll"><table><thead><tr><th>Client</th><th>City</th><th>Application ID</th><th>Status</th><th>Updated</th><th>Action</th></tr></thead>
            <tbody>{filtered.map(client => <tr key={client.id}><td><strong>{client.name}</strong><small>{client.email}</small></td><td>{client.city}</td><td>{client.id}</td><td><span className={`status-pill status-${client.status.toLowerCase().replace(/ /g, '-')}`}>{client.status}</span></td><td>{client.updated}</td><td><button type="button" className="view-button" onClick={() => setSelected(client)}>View</button></td></tr>)}</tbody>
          </table></div>
          {query.isSuccess && filtered.length === 0 && <div className="empty-state">No clients match your search. Try another keyword or status.</div>}
        </section>
        {selected && <div className="modal-backdrop" onClick={() => setSelected(null)}>
          <section className="client-modal" role="dialog" aria-modal="true" aria-labelledby="client-detail-title" onClick={event => event.stopPropagation()}>
            <button className="modal-close" onClick={() => setSelected(null)} aria-label="Close client details">×</button>
            <span className="dashboard-eyebrow">APPLICATION DETAILS</span><h2 id="client-detail-title">{selected.name}</h2>
            <dl><dt>Application ID</dt><dd>{selected.id}</dd><dt>Email</dt><dd>{selected.email}</dd><dt>City</dt><dd>{selected.city}</dd><dt>Status</dt><dd>{selected.status}</dd><dt>Last updated</dt><dd>{selected.updated}</dd></dl>
            <Link to={'/kyc/'+selected.id}>{['Draft','Needs Changes'].includes(selected.status)?'Edit application':'View application'}</Link>
            {selected.status==='Draft' && <button disabled={removal.isPending} onClick={()=>{if(window.confirm('Delete this draft permanently?')) removal.mutate(selected.id);}}>Delete draft</button>}
            <button className="modal-done" onClick={() => setSelected(null)}>Close</button>
          </section>
        </div>}
      </main>
    </div>
  );
}

