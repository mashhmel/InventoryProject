import React, { createContext, useContext, useState, useCallback } from 'react';
import { SEED_USERS, SEED_INVENTORIES, SEED_HISTORIES } from '../data/seed';
import { hashPassword } from '../utils/helpers';

const AppContext = createContext(null);

// ── localStorage helpers ──
function load(key, fallback) {
  try {
    const raw = localStorage.getItem(key);
    return raw ? JSON.parse(raw) : fallback;
  } catch { return fallback; }
}
function save(key, value) {
  try { localStorage.setItem(key, JSON.stringify(value)); } catch {}
}

// Merge seed data with saved data so demo accounts always exist
function initUsers() {
  const saved = load('inv_users', []);
  const merged = [...SEED_USERS];
  saved.forEach(u => { if (!merged.find(m => m.id === u.id)) merged.push(u); });
  save('inv_users', merged);
  return merged;
}
function initInventories() {
  const saved = load('inv_inventories', {});
  const merged = { ...SEED_INVENTORIES, ...saved };
  save('inv_inventories', merged);
  return merged;
}
function initHistories() {
  const saved = load('inv_histories', {});
  const merged = { ...SEED_HISTORIES, ...saved };
  save('inv_histories', merged);
  return merged;
}

export function AppProvider({ children }) {
  const [users,       setUsers]       = useState(initUsers);
  const [inventories, setInventories] = useState(initInventories);
  const [histories,   setHistories]   = useState(initHistories);
  const [currentUser, setCurrentUser] = useState(() => load('inv_currentUser', null));

  // Setters that also persist to localStorage
  const persistUsers = useCallback((fn) => {
    setUsers(prev => {
      const next = typeof fn === 'function' ? fn(prev) : fn;
      save('inv_users', next);
      return next;
    });
  }, []);

  const persistInventories = useCallback((fn) => {
    setInventories(prev => {
      const next = typeof fn === 'function' ? fn(prev) : fn;
      save('inv_inventories', next);
      return next;
    });
  }, []);

  const persistHistories = useCallback((fn) => {
    setHistories(prev => {
      const next = typeof fn === 'function' ? fn(prev) : fn;
      save('inv_histories', next);
      return next;
    });
  }, []);

  /* ── Auth ── */
  const login = useCallback((id, password) => {
    const user = users.find(u => u.id === id);
    if (!user || user.passwordHash !== hashPassword(password)) {
      throw new Error('Invalid user ID or password.');
    }
    save('inv_currentUser', user);
    setCurrentUser(user);
  }, [users]);

  const register = useCallback((id, username, password) => {
    if (!id || !username || password.length < 4)
      throw new Error('All fields are required; password must be at least 4 characters.');
    if (users.find(u => u.id === id))
      throw new Error('User ID already taken.');

    const newUser = { id, username, passwordHash: hashPassword(password) };
    persistUsers(prev => [...prev, newUser]);
    persistInventories(prev => ({ ...prev, [id]: [] }));
    persistHistories(prev =>   ({ ...prev, [id]: [] }));
    return newUser;
  }, [users, persistUsers, persistInventories, persistHistories]);

  const logout = useCallback(() => {
    save('inv_currentUser', null);
    setCurrentUser(null);
  }, []);

  /* ── Inventory helpers ── */
  const getProducts = useCallback(() =>
    currentUser ? (inventories[currentUser.id] || []) : [],
  [currentUser, inventories]);

  const getHistory = useCallback(() =>
    currentUser ? (histories[currentUser.id] || []) : [],
  [currentUser, histories]);

  const pushHistory = useCallback((action) => {
    persistHistories(prev => ({
      ...prev,
      [currentUser.id]: [...(prev[currentUser.id] || []), action],
    }));
  }, [currentUser, persistHistories]);

  const mutateProducts = useCallback((fn) => {
    persistInventories(prev => ({
      ...prev,
      [currentUser.id]: fn(prev[currentUser.id] || []),
    }));
  }, [currentUser, persistInventories]);

  /* ── Product operations (mirrors Inventory.java) ── */
  const addProduct = useCallback((product) => {
    const prods = inventories[currentUser.id] || [];
    if (prods.find(p => p.productId === product.productId))
      throw new Error(`Product ID already exists: ${product.productId}`);
    mutateProducts(prev => [...prev, product]);
    pushHistory(`ADD: ${product.productId} - ${product.name}`);
  }, [inventories, currentUser, mutateProducts, pushHistory]);

  const updateProduct = useCallback((productId, { name, category, price, quantity }) => {
    const prods = inventories[currentUser.id] || [];
    const existing = prods.find(p => p.productId === productId);
    if (!existing) throw new Error(`Product not found: ${productId}`);
    const before = JSON.stringify(existing);
    mutateProducts(prev => prev.map(p =>
      p.productId !== productId ? p : { ...p, name, category, price, quantity }
    ));
    pushHistory(`UPDATE: ${productId} | before: ${before}`);
  }, [inventories, currentUser, mutateProducts, pushHistory]);

  const removeProduct = useCallback((productId) => {
    const prods = inventories[currentUser.id] || [];
    const p = prods.find(p => p.productId === productId);
    if (!p) throw new Error(`Product not found: ${productId}`);
    mutateProducts(prev => prev.filter(p => p.productId !== productId));
    pushHistory(`REMOVE: ${productId} - ${p.name}`);
  }, [inventories, currentUser, mutateProducts, pushHistory]);

  const restockProduct = useCallback((productId, amount) => {
    if (amount <= 0) throw new Error('Restock amount must be positive.');
    const prods = inventories[currentUser.id] || [];
    if (!prods.find(p => p.productId === productId))
      throw new Error(`Product not found: ${productId}`);
    mutateProducts(prev => prev.map(p =>
      p.productId === productId ? { ...p, quantity: p.quantity + amount } : p
    ));
    pushHistory(`RESTOCK: ${productId} +${amount}`);
  }, [inventories, currentUser, mutateProducts, pushHistory]);

  return (
    <AppContext.Provider value={{
      currentUser,
      login, register, logout,
      getProducts, getHistory,
      addProduct, updateProduct, removeProduct, restockProduct,
    }}>
      {children}
    </AppContext.Provider>
  );
}

export function useApp() {
  const ctx = useContext(AppContext);
  if (!ctx) throw new Error('useApp must be used within AppProvider');
  return ctx;
}
