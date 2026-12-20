import type { ComponentPropsWithRef } from 'react';

type Props = ComponentPropsWithRef<'input'> & { label: string; error?: string };
// React 19 passes ref as a prop, including refs supplied by React Hook Form.
export default function Input({ label, error, id, className = '', ...props }: Props) {
  return <label className="flex flex-col gap-2 text-sm font-semibold">
    {label}
    <input id={id} aria-invalid={!!error} aria-describedby={error && id ? id + '-error' : undefined}
      className={`rounded-lg border border-solid border-slate-300 bg-white px-3 py-2.5 text-sm focus-visible:outline-2 focus-visible:outline-blue-500 ${className}`} {...props} />
    {error && <span id={id ? id + '-error' : undefined} role="alert" className="text-red-700 text-xs">{error}</span>}
  </label>;
}
