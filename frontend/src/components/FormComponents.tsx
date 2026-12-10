import type { ReactNode } from 'react';
import type { ReservationStatus } from '../types';

export function Field({label, children}: {label: string; children: ReactNode}) { return <label className="field"><span>{label}</span>{children}</label>; }
export function Notice({error, message}: {error?: string; message?: string}) { return error ? <div role="alert" className="notice error">{error}</div> : message ? <div role="status" className="notice success">{message}</div> : null; }
export function Status({value}: {value: ReservationStatus}) { return <span className={'status '+value.toLowerCase()}>{value === 'CONFIRMED' ? 'Confirmed' : 'Cancelled'}</span>; }
