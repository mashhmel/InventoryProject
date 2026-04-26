import React, { useState } from 'react';
import { useApp } from '../context/AppContext';
import styles from './Form.module.css';

export default function RestockForm({ onClose }) {
  const { restockProduct, getProducts } = useApp();
  const products = getProducts();
  const [productId, setProductId] = useState('');
  const [amount,    setAmount]    = useState('');
  const [error,     setError]     = useState('');

  const handleRestock = () => {
    const qty = parseInt(amount, 10);
    if (!productId.trim())      { setError('Please enter or select a product ID.'); return; }
    if (isNaN(qty) || qty <= 0) { setError('Quantity must be a positive integer.'); return; }
    try {
      restockProduct(productId.trim(), qty);
      onClose();
    } catch (e) {
      setError(e.message);
    }
  };

  return (
    <div className={styles.form}>
      <label className={styles.label}>
        Product
        <select className={styles.input} value={productId} onChange={e => setProductId(e.target.value)}>
          <option value="">Select a product…</option>
          {products.map(p => (
            <option key={p.productId} value={p.productId}>
              {p.productId} — {p.name} (qty: {p.quantity})
            </option>
          ))}
        </select>
      </label>
      <label className={styles.label}>
        Add quantity
        <input className={styles.input} type="number" min="1" step="1" value={amount} onChange={e => setAmount(e.target.value)} placeholder="10" />
      </label>
      {error && <p className={styles.error}>{error}</p>}
      <div className={styles.footer}>
        <button className={styles.cancel} onClick={onClose}>Cancel</button>
        <button className={styles.save}   onClick={handleRestock}>Restock</button>
      </div>
    </div>
  );
}
