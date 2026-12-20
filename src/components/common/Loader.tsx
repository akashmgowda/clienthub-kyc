export default function Loader({ label = 'Loading…' }: { label?: string }) {
  return <div className="flex items-center gap-3 p-4 text-slate-600" role="status"><span aria-hidden="true" className="inline-block h-5 w-5 animate-spin rounded-full border-2 border-solid border-blue-200 border-t-blue-700 motion-reduce:animate-none" />{label}</div>;
}
