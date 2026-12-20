import type { ButtonHTMLAttributes } from 'react';

export default function Button({ className = '', type = 'button', ...props }: ButtonHTMLAttributes<HTMLButtonElement>) {
  return <button type={type} className={`rounded-lg border border-solid border-blue-700 bg-blue-700 px-4 py-2.5 text-sm font-semibold text-white cursor-pointer hover:bg-blue-800 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-blue-600 disabled:opacity-50 disabled:cursor-not-allowed ${className}`} {...props} />;
}
