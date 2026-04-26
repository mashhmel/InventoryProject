import React from 'react';
import { useApp } from './context/AppContext';
import AuthScreen from './components/AuthScreen';
import Dashboard from './components/Dashboard';

export default function App() {
  const { currentUser } = useApp();
  return currentUser ? <Dashboard /> : <AuthScreen />;
}
