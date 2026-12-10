import { useState } from 'react';
import type { FormEvent } from 'react';
import { api, errorMessage } from '../api';
import type { User } from '../types';
import { Field, Notice } from '../components/FormComponents';

export default function LoginPage({onLogin}: {onLogin: (user: User) => void}) {
  const [register,setRegister] = useState(false), [name,setName] = useState(''), [email,setEmail] = useState(''), [password,setPassword] = useState(''), [error,setError] = useState(''), [busy,setBusy] = useState(false);
  async function submit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault(); setError(''); setBusy(true);
    try { onLogin(await api<User>(register ? '/register' : '/login', 'POST', {fullName:name,email,password})); }
    catch(e) { setError(errorMessage(e)); } finally { setBusy(false); }
  }
  return <main className="auth-layout">
    <section className="auth-brand"><div className="brand"><span className="brand-mark">K</span>KarenReserve</div><div><p className="eyebrow">YOUR TABLE AWAITS</p><h1>Good food.<br/>Great company.</h1><p>Reserve your favorite table and pre-order the dishes you love — all in one place.</p><div className="auth-tags"><span>Table bookings</span><span>Food reservations</span></div></div><small>Made for memorable meals.</small></section>
    <section className="auth-form"><div className="auth-inner"><p className="eyebrow">WELCOME {register ? 'TO KARENRESERVE' : 'BACK'}</p><h2>{register ? 'Create an account' : 'Sign in'}</h2><p className="muted">{register ? 'Reserve a table and plan your next meal.' : 'Sign in to manage your reservations.'}</p><Notice error={error}/><form onSubmit={submit}>
      {register && <Field label="Full name"><input required maxLength={100} value={name} onChange={e=>setName(e.target.value)} placeholder="Juan dela Cruz"/></Field>}
      <Field label="Email address"><input required type="email" value={email} onChange={e=>setEmail(e.target.value)} placeholder="you@example.com"/></Field>
      <Field label="Password"><input required type="password" minLength={register ? 8 : undefined} value={password} onChange={e=>setPassword(e.target.value)} placeholder={register ? 'At least 8 characters' : 'Enter your password'}/></Field>
      <button disabled={busy} className="primary wide">{busy ? 'Please wait…' : register ? 'Create account' : 'Sign in'}</button>
    </form><p className="switch">{register ? 'Already have an account?' : 'New to KarenReserve?'} <button className="text-button" onClick={()=>{setRegister(!register);setError('');}}>{register ? 'Sign in' : 'Register'}</button></p></div></section>
  </main>;
}

