import React, { useState } from 'react';
import { useApp } from '../context/AppContext';
import styles from './AuthScreen.module.css';

export default function AuthScreen() {
  const { login, register } = useApp();
  const [mode, setMode] = useState('login'); // 'login' | 'register'
  const [form, setForm] = useState({ id: '', username: '', password: '' });
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const set = (k) => (e) => setForm(f => ({ ...f, [k]: e.target.value }));

  const handleLogin = () => {
    setError('');
    try {
      login(form.id.trim(), form.password);
    } catch (err) {
      setError(err.message);
    }
  };

  const handleRegister = () => {
    setError(''); setSuccess('');
    try {
      register(form.id.trim(), form.username.trim(), form.password);
      setSuccess('Account created! You can now sign in.');
      setForm({ id: '', username: '', password: '' });
      setMode('login');
    } catch (err) {
      setError(err.message);
    }
  };

  const handleKey = (e) => {
    if (e.key === 'Enter') mode === 'login' ? handleLogin() : handleRegister();
  };

  return (
    <div className={styles.screen}>
      <div className={styles.brand}>
        <span className={styles.brandIcon}>▦</span>
        <h1 className={styles.brandName}>Inventory<span>OS</span></h1>
        <p className={styles.brandSub}>Multi-user product management</p>
      </div>

      <div className={styles.card}>
        <div className={styles.tabs}>
          <button className={mode === 'login' ? styles.tabActive : styles.tab} onClick={() => { setMode('login'); setError(''); setSuccess(''); }}>Sign in</button>
          <button className={mode === 'register' ? styles.tabActive : styles.tab} onClick={() => { setMode('register'); setError(''); setSuccess(''); }}>Register</button>
        </div>

        <div className={styles.fields}>
          <label className={styles.label}>User ID
            <input className={styles.input} value={form.id} onChange={set('id')} onKeyDown={handleKey} placeholder="e.g. 001" autoComplete="username" />
          </label>

          {mode === 'register' && (
            <label className={styles.label}>Display name
              <input className={styles.input} value={form.username} onChange={set('username')} onKeyDown={handleKey} placeholder="Your name" />
            </label>
          )}

          <label className={styles.label}>Password
            <input className={styles.input} type="password" value={form.password} onChange={set('password')} onKeyDown={handleKey} placeholder="••••••" autoComplete={mode === 'login' ? 'current-password' : 'new-password'} />
          </label>

          {error   && <p className={styles.error}>{error}</p>}
          {success && <p className={styles.success}>{success}</p>}

          <button className={styles.submit} onClick={mode === 'login' ? handleLogin : handleRegister}>
            {mode === 'login' ? 'Sign in' : 'Create account'}
          </button>
        </div>

        <p className={styles.hint}>Demo: user ID <code>001</code> · password <code>test</code></p>
      </div>
    </div>
  );
}
