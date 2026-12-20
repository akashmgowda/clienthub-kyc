import type { ReactNode } from 'react';

export default function Alert({ children, error = true }: { children: ReactNode; error?: boolean }) {
  return <div role={error ? 'alert' : 'status'} className={`rounded-lg border border-solid p-3 text-sm my-3 ${error ? 'bg-red-50 text-red-800 border-red-200' : 'bg-green-50 text-green-800 border-green-200'}`}>{children}</div>;
}
